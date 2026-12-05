package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import entidad.Evento;
import interfaces.EventoInterface;
import util.MySQLConnection;
import util.enums.EstadoBoleteria;

public class EventoModel implements EventoInterface {

	@Override
	public int registrarEvento(Evento evento) {
		
		int value = 0;
		
		String sql = "INSERT INTO eventos (id_categoria, id_usuario, nombre, descripcion, lugar, direccion, fecha_evento, imagen) "
				+ "VALUES (?,?,?,?,?,?,?,?) ";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);) {

			psm.setInt(1,evento.getIdCategoria());
			psm.setInt(2,evento.getIdUsuario());
			psm.setString(3,evento.getNombre());
			psm.setString(4,evento.getDescripcion());
			psm.setString(5,evento.getLugar());
			psm.setString(6,evento.getDireccion());
			psm.setTimestamp(7,Timestamp.valueOf(evento.getFechaEvento()));
			psm.setString(8, evento.getImagen());
			psm.executeUpdate();

			try (ResultSet claves = psm.getGeneratedKeys()) {
				if (claves.next()) {
					value = claves.getInt(1);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}

	@Override
	public List<Evento> listarEvento() {
		
		List<Evento> lista = new ArrayList<>();
		
		// Los mas proximos/recientes primero: es lo que el administrador revisa mas seguido
		String sql = "SELECT * FROM eventos ORDER BY fecha_evento DESC";
		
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
	public List<Evento> listarEventosPublicados() {
		return buscarEventosPublicados(null, null, null, null, 0);
	}

	@Override
	public List<Evento> buscarEventosPublicados(String texto, String fecha, String ubicacion, String precio, int idCategoria) {

		List<Evento> lista = new ArrayList<>();
		List<Object> parametros = new ArrayList<>();

		// Un borrador o un evento que ya paso no se puede comprar, asi que no se muestra al publico
		// Ademas de los datos del evento, la tarjeta de la cartelera necesita su categoria,
		// el precio mas bajo y cuantas entradas quedan (solo de las zonas activas)
		StringBuilder sql = new StringBuilder(
				"SELECT e.*, c.nombre AS nombre_categoria, "
				+ "(SELECT MIN(tp.precio) FROM tickets tp WHERE tp.id_evento = e.id_evento AND tp.estado = TRUE) AS precio_desde, "
				+ "(SELECT COALESCE(SUM(ts.stock), 0) FROM tickets ts WHERE ts.id_evento = e.id_evento AND ts.estado = TRUE) AS stock_disponible "
				+ "FROM eventos e INNER JOIN categorias c ON c.id_categoria = e.id_categoria "
				+ "WHERE e.estado = ? AND e.fecha_evento >= NOW()");
		parametros.add(EstadoBoleteria.PUBLICADO.name());

		if (texto != null && !texto.isBlank()) {
			sql.append(" AND (e.nombre LIKE ? OR e.descripcion LIKE ?)");
			String patron = "%" + escaparLike(texto.trim()) + "%";
			parametros.add(patron);
			parametros.add(patron);
		}

		if (ubicacion != null && !ubicacion.isBlank()) {
			sql.append(" AND (e.lugar LIKE ? OR e.direccion LIKE ?)");
			String patron = "%" + escaparLike(ubicacion.trim()) + "%";
			parametros.add(patron);
			parametros.add(patron);
		}

		// Los trozos de SQL salen de este switch, nunca del texto que manda el navegador
		String condicionFecha = switch (fecha == null ? "" : fecha) {
			case "hoy" -> " AND DATE(e.fecha_evento) = CURDATE()";
			case "manana" -> " AND DATE(e.fecha_evento) = CURDATE() + INTERVAL 1 DAY";
			// Modo 1: la semana va de lunes a domingo, como en Peru
			case "semana" -> " AND YEARWEEK(e.fecha_evento, 1) = YEARWEEK(CURDATE(), 1)";
			case "mes" -> " AND YEAR(e.fecha_evento) = YEAR(CURDATE()) AND MONTH(e.fecha_evento) = MONTH(CURDATE())";
			default -> "";
		};
		sql.append(condicionFecha);

		String condicionPrecio = switch (precio == null ? "" : precio) {
			case "gratis" -> "t.precio = 0";
			case "0-50" -> "t.precio BETWEEN 0 AND 50";
			case "50-100" -> "t.precio BETWEEN 50 AND 100";
			case "100+" -> "t.precio > 100";
			default -> "";
		};
		if (!condicionPrecio.isEmpty()) {
			// Un evento tiene varias zonas: entra si al menos una entrada activa cae en el rango
			sql.append(" AND EXISTS (SELECT 1 FROM tickets t WHERE t.id_evento = e.id_evento AND t.estado = TRUE AND ")
					.append(condicionPrecio).append(")");
		}

		if (idCategoria > 0) {
			sql.append(" AND e.id_categoria = ?");
			parametros.add(idCategoria);
		}

		sql.append(" ORDER BY e.fecha_evento");

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql.toString());) {
			for (int i = 0; i < parametros.size(); i++) {
				psm.setObject(i + 1, parametros.get(i));
			}
			try (ResultSet rs = psm.executeQuery();) {
				while (rs.next()) {
					Evento evento = mapear(rs);
					evento.setNombreCategoria(rs.getString("nombre_categoria"));
					// null si el evento no tiene zonas activas: la tarjeta lo muestra como "Entradas pronto"
					evento.setPrecioDesde(rs.getBigDecimal("precio_desde"));
					evento.setStockDisponible(rs.getInt("stock_disponible"));
					lista.add(evento);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return lista;
	}

	@Override
	public Evento obtenerEvento(int idEvento) {

		Evento evento = null;
		
		String sql = "SELECT * FROM eventos WHERE id_evento = ?";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {
			psm.setInt(1, idEvento);
			try (ResultSet rs = psm.executeQuery();){
				if (rs.next()) {
					evento = mapear(rs);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return evento;
	}

	@Override
	public int actualizarEvento(Evento evento) {

		int value = 0;
		
		String sql = "UPDATE eventos SET id_categoria = ?, id_usuario = ?, "
				+ "nombre = ?, descripcion = ?, lugar = ?, direccion = ?, "
				+ "fecha_evento = ?, imagen = ?, estado = ? "
				+ "WHERE id_evento = ?";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setInt(1, evento.getIdCategoria());
			psm.setInt(2, evento.getIdUsuario());
			psm.setString(3, evento.getNombre());
			psm.setString(4, evento.getDescripcion());
			psm.setString(5, evento.getLugar());
			psm.setString(6, evento.getDireccion());
			psm.setTimestamp(7, Timestamp.valueOf(evento.getFechaEvento()));
			psm.setString(8, evento.getImagen());
			psm.setString(9, evento.getEstado().name());
			psm.setInt(10, evento.getId());
			
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}

	@Override
	public int eliminarEvento(int idEvento) {

		int value = 0;
		
		String sql = "DELETE FROM eventos "
				+ "WHERE id_evento = ?";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {			
			psm.setInt(1, idEvento);
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}
	
	// En LIKE, % y _ son comodines: sin escaparlos, buscar "%" devolveria todos los eventos
	private String escaparLike(String valor) {
		return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

	private Evento mapear(ResultSet rs ) throws SQLException {

		Evento evnt = new Evento();
		evnt.setId(rs.getInt("id_evento"));
		evnt.setIdCategoria(rs.getInt("id_categoria"));
		evnt.setIdUsuario(rs.getInt("id_usuario"));
		evnt.setNombre(rs.getString("nombre"));
		evnt.setDescripcion(rs.getString("descripcion"));
		evnt.setLugar(rs.getString("lugar"));
		evnt.setDireccion(rs.getString("direccion"));
		evnt.setFechaEvento(rs.getTimestamp("fecha_evento").toLocalDateTime());
		evnt.setImagen(rs.getString("imagen"));
		evnt.setEstado(EstadoBoleteria.valueOf(rs.getString("estado")));
		evnt.setFechaRegistro(rs.getTimestamp("fecha_registro").toLocalDateTime());
		
		return evnt;
	}

}
