package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import entidad.Trabajador;
import interfaces.TrabajadorInterface;
import util.Constantes;
import util.MySQLConnection;

// No hay tabla trabajadores: un trabajador es una fila de usuarios con rol TRABAJADOR
public class TrabajadorModel implements TrabajadorInterface {

	private static final String ID_ROL_TRABAJADOR = "(SELECT id_rol FROM roles WHERE nombre = ?)";

	@Override
	public int registrarTrabajador(Trabajador trabajador) {

		int value = 0;

		// SHA2 igual que sp_login, si no la clave guardada nunca coincidiria al iniciar sesion
		String sql = "INSERT INTO usuarios (usuario, clave, nombres, apellidos, correo, cargo, id_rol) "
				+ "VALUES (?, SHA2(?, 256), ?, ?, ?, ?, " + ID_ROL_TRABAJADOR + ")";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setString(1, trabajador.getUsuario());
			psm.setString(2, trabajador.getPassword());
			psm.setString(3, trabajador.getNombre());
			psm.setString(4, trabajador.getApellido());
			psm.setString(5, trabajador.getEmail());
			psm.setString(6, trabajador.getCargo());
			psm.setString(7, Constantes.ROL_TRABAJADOR_STRING);
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

		return value;
	}

	@Override
	public List<Trabajador> listarTrabajador() {

		List<Trabajador> lista = new ArrayList<>();

		String sql = "SELECT * FROM usuarios WHERE id_rol = " + ID_ROL_TRABAJADOR
				+ " ORDER BY apellidos, nombres";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {
			psm.setString(1, Constantes.ROL_TRABAJADOR_STRING);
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

	@Override
	public Trabajador obtenerTrabajador(int idTrabajador) {

		Trabajador trabajador = null;

		String sql = "SELECT * FROM usuarios WHERE id_usuario = ? AND id_rol = " + ID_ROL_TRABAJADOR;

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {
			psm.setInt(1, idTrabajador);
			psm.setString(2, Constantes.ROL_TRABAJADOR_STRING);
			try (ResultSet rs = psm.executeQuery();){
				if (rs.next()) {
					trabajador = mapear(rs);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return trabajador;
	}

	@Override
	public int actualizarTrabajador(Trabajador trabajador) {

		int value = 0;

		// Con password null, SHA2 da NULL y COALESCE conserva la clave actual
		String sql = "UPDATE usuarios SET usuario = ?, nombres = ?, apellidos = ?, "
				+ "correo = ?, clave = COALESCE(SHA2(?, 256), clave), cargo = ?, estado = ? "
				+ "WHERE id_usuario = ? AND id_rol = " + ID_ROL_TRABAJADOR;

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setString(1, trabajador.getUsuario());
			psm.setString(2, trabajador.getNombre());
			psm.setString(3, trabajador.getApellido());
			psm.setString(4, trabajador.getEmail());
			psm.setString(5, trabajador.getPassword());
			psm.setString(6, trabajador.getCargo());
			psm.setBoolean(7, trabajador.isEstado());
			psm.setInt(8, trabajador.getId());
			psm.setString(9, Constantes.ROL_TRABAJADOR_STRING);
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

		return value;
	}

	@Override
	public int eliminarTrabajador(int idTrabajador) {

		int value = 0;

		// El filtro por rol evita que desde aqui se borre un administrador o un cliente
		String sql = "DELETE FROM usuarios WHERE id_usuario = ? AND id_rol = " + ID_ROL_TRABAJADOR;

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {
			psm.setInt(1, idTrabajador);
			psm.setString(2, Constantes.ROL_TRABAJADOR_STRING);
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

		return value;
	}

	// La clave no se lee: en la BD solo esta el hash y no sirve fuera de sp_login
	private Trabajador mapear(ResultSet rs ) throws SQLException {

		Trabajador t = new Trabajador();
		t.setId(rs.getInt("id_usuario"));
		t.setUsuario(rs.getString("usuario"));
		t.setNombre(rs.getString("nombres"));
		t.setApellido(rs.getString("apellidos"));
		t.setEmail(rs.getString("correo"));
		t.setCargo(rs.getString("cargo"));
		t.setEstado(rs.getBoolean("estado"));

		Timestamp registro = rs.getTimestamp("fecha_registro");
		if (registro != null) {
			t.setFechaRegistro(registro.toLocalDateTime());
		}

		return t;
	}

	// Sin filtro de rol: el correo es UNIQUE en toda la tabla usuarios
	@Override
	public boolean existeCorreo(String correo, int idExcluir) {
		boolean existe = false;

		String sql = "SELECT COUNT(id_usuario) FROM usuarios WHERE correo = ? AND id_usuario <> ?";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setString(1, correo);
			psm.setInt(2, idExcluir);
			try (ResultSet rs = psm.executeQuery()){
				if (rs.next()) {
					existe = rs.getInt(1) > 0;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return existe;
	}

}
