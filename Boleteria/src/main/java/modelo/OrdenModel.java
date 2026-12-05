package modelo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import entidad.DetalleOrden;
import entidad.Orden;
import interfaces.OrdenInterface;
import util.MySQLConnection;
import util.enums.EstadoOrden;

public class OrdenModel implements OrdenInterface {

	@Override
	public int registrarOrden(Orden orden) {

		int value = 0;
		
		String sql = "INSERT INTO ordenes (id_usuario, codigo, total) "
				+ "VALUES (?,?,?) ";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setInt(1, orden.getIdUsuario());
			psm.setString(2, orden.getCodigo());
			psm.setBigDecimal(3, orden.getTotal());
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}

	@Override
	public int registrarCompra(int idUsuario, List<DetalleOrden> detalles) {

		// Revisar y descontar en un solo UPDATE: si se hiciera en dos pasos, dos compras simultaneas
		// podrian ver "queda 1" y vender la misma entrada. El JOIN impide comprar en borradores o eventos pasados.
		String descontarStock = "UPDATE tickets t INNER JOIN eventos e ON t.id_evento = e.id_evento "
				+ "SET t.stock = t.stock - ? "
				+ "WHERE t.id_ticket = ? AND t.stock >= ? AND t.estado = TRUE "
				+ "AND e.estado = 'PUBLICADO' AND e.fecha_evento >= NOW()";
		String leerPrecio = "SELECT precio FROM tickets WHERE id_ticket = ?";
		String insertarOrden = "INSERT INTO ordenes (id_usuario, codigo, total, estado) VALUES (?, ?, ?, ?)";
		String insertarDetalle = "INSERT INTO detalle_orden (id_orden, id_ticket, cantidad, precio_unitario, subtotal) "
				+ "VALUES (?, ?, ?, ?, ?)";

		try (Connection cn = MySQLConnection.getConnection()) {
			// Sin esto cada sentencia se guarda sola y un fallo a la mitad dejaria stock descontado sin orden
			cn.setAutoCommit(false);
			try {
				BigDecimal total = BigDecimal.ZERO;

				for (DetalleOrden detalle : detalles) {
					try (PreparedStatement psm = cn.prepareStatement(descontarStock)) {
						psm.setInt(1, detalle.getCantidad());
						psm.setInt(2, detalle.getIdTicket());
						psm.setInt(3, detalle.getCantidad());
						if (psm.executeUpdate() == 0) {
							cn.rollback();
							return 0;
						}
					}

					// El precio se toma de la BD: el del formulario se puede editar desde el navegador
					try (PreparedStatement psm = cn.prepareStatement(leerPrecio)) {
						psm.setInt(1, detalle.getIdTicket());
						try (ResultSet rs = psm.executeQuery()) {
							rs.next();
							BigDecimal precio = rs.getBigDecimal("precio");
							BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(detalle.getCantidad()));
							detalle.setPrecioUnitario(precio);
							detalle.setSubTotal(subtotal);
							total = total.add(subtotal);
						}
					}
				}

				int idOrden;
				try (PreparedStatement psm = cn.prepareStatement(insertarOrden, Statement.RETURN_GENERATED_KEYS)) {
					psm.setInt(1, idUsuario);
					psm.setString(2, generarCodigo());
					psm.setBigDecimal(3, total);
					psm.setString(4, EstadoOrden.PAGADA.name());
					psm.executeUpdate();
					try (ResultSet claves = psm.getGeneratedKeys()) {
						claves.next();
						idOrden = claves.getInt(1);
					}
				}

				for (DetalleOrden detalle : detalles) {
					try (PreparedStatement psm = cn.prepareStatement(insertarDetalle)) {
						psm.setInt(1, idOrden);
						psm.setInt(2, detalle.getIdTicket());
						psm.setInt(3, detalle.getCantidad());
						psm.setBigDecimal(4, detalle.getPrecioUnitario());
						psm.setBigDecimal(5, detalle.getSubTotal());
						psm.executeUpdate();
					}
				}

				cn.commit();
				return idOrden;

			} catch (Exception e) {
				cn.rollback();
				throw e;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return 0;
	}

	@Override
	public List<Orden> listarOrdenesPorUsuario(int idUsuario) {

		List<Orden> lista = new ArrayList<>();

		String sql = "SELECT * FROM ordenes WHERE id_usuario = ? "
				+ "ORDER BY fecha_orden DESC, id_orden DESC";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {
			psm.setInt(1, idUsuario);
			try (ResultSet rs = psm.executeQuery();) {
				while (rs.next()) {
					lista.add(mapear(rs));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return lista;
	}

	private String generarCodigo() {
		String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"));
		String azar = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
		return "ORD-" + fecha + "-" + azar;
	}

	@Override
	public List<Orden> listarOrden() {
		
		List<Orden> lista = new ArrayList<>();
		
		String sql = "SELECT * FROM ordenes";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);
				ResultSet rs = psm.executeQuery();	) {

			while(rs.next()) {
				lista.add(mapear(rs));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		
		return lista;
	}

	@Override
	public Orden obtenerOrden(int idOrden) {
		
		Orden orden = null;
		
		String sql = "SELECT * FROM ordenes WHERE id_orden = ?";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {
			psm.setInt(1, idOrden);
			try (ResultSet rs = psm.executeQuery();){
				if (rs.next()) {
					orden = mapear(rs);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return orden;
	}

	@Override
	public int actualizarOrden(Orden orden) {

		int value = 0;
		
		String sql = "UPDATE ordenes SET id_usuario = ?, codigo = ?, "
				+ "fecha_orden = ?, total = ?, estado = ? "
				+ "WHERE id_orden = ?";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setInt(1, orden.getIdUsuario());
			psm.setString(2, orden.getCodigo());
			psm.setTimestamp(3, Timestamp.valueOf(orden.getFechaOrden()));
			psm.setBigDecimal(4, orden.getTotal());
			psm.setString(5, orden.getEstado().name());
			psm.setInt(6, orden.getId());
			
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}

	@Override
	public int eliminarOrden(int idOrden) {

		int value = 0;
		
		String sql = "DELETE FROM ordenes "
				+ "WHERE id_orden = ?";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {			
			psm.setInt(1, idOrden);
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}
	
	private Orden mapear(ResultSet rs ) throws SQLException {

		Orden orden = new Orden();
		orden.setId(rs.getInt("id_orden"));
		orden.setIdUsuario(rs.getInt("id_usuario"));
		orden.setCodigo(rs.getString("codigo"));
		orden.setFechaOrden(rs.getTimestamp("fecha_orden").toLocalDateTime());
		orden.setTotal(rs.getBigDecimal("total"));
		orden.setEstado(EstadoOrden.valueOf(rs.getString("estado")));
		
		return orden;
	}
}
