package modelo;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import entidad.Rol;
import entidad.Usuario;
import interfaces.UsuarioInterface;
import util.MySQLConnection;

public class UsuarioModel implements UsuarioInterface {
	
	@Override
	public Usuario login(String usuario, String clave) {
		Usuario u = null;
		
		try (Connection cn = MySQLConnection.getConnection();
				CallableStatement cs = cn.prepareCall("{call sp_login (?,?)}");
				){
			cs.setString(1, usuario);
			cs.setString(2, clave);

			try(ResultSet rs = cs.executeQuery()){
				if(rs.next()) {
					u = mapear(rs);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return u;
	}

	@Override
	public int registrarAcceso(int idUsuario) {
		
		int value = 0;
		
		try (Connection cn = MySQLConnection.getConnection();
				CallableStatement cs = cn.prepareCall("{call sp_registrar_acceso(?)}")) {
			cs.setInt(1, idUsuario);
			value = cs.executeUpdate();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return value;
	}
	
	@Override
	public Usuario obtenerUsuario(int idUsuario) {
		
		Usuario u = null;

		try (Connection cn = MySQLConnection.getConnection();
				CallableStatement cs = cn.prepareCall("{call sp_obtener_usuario (?)}");
				){
			cs.setInt(1, idUsuario);
			
			try(ResultSet rs = cs.executeQuery()){
				if(rs.next()) {
					u = mapear(rs);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return u;
	}

	@Override
	public int actualizarUsuario(Usuario usuario) {
		
		int value = 0;
		try (Connection cn = MySQLConnection.getConnection();
				CallableStatement cs = cn.prepareCall("{call sp_actualizar_datos_usuario(?,?,?,?)}")) {
			cs.setInt(1, usuario.getId());
			cs.setString(2,usuario.getNombres());
			cs.setString(3,usuario.getApellidos());
			cs.setString(4, usuario.getCorreo());
			value = cs.executeUpdate();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return value;
	}

	@Override
	public int eliminarUsuario(int idUsuario) {
		
		int value = 0;
		
		String sql = "DELETE FROM usuarios "
				+ "WHERE id_usuario = ?";
		
		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {			
			psm.setInt(1, idUsuario);
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return value;
	}
	
	private Usuario mapear(ResultSet rs ) throws SQLException {

		Rol rol = new Rol();
		rol.setId(rs.getInt("id_Rol"));
		rol.setNombre(rs.getString("rol"));

		Usuario  u = new Usuario();
		u.setId(rs.getInt("id_Usuario"));
		u.setUsuario(rs.getString("usuario"));
		u.setNombres(rs.getString("nombres"));
		u.setApellidos(rs.getString("apellidos"));
		u.setCorreo(rs.getString("correo"));
		u.setRol(rol);

		Timestamp acceso= rs.getTimestamp("ultimo_Acceso");
		
		if(acceso !=null ) {
			u.setUltimoAcceso(acceso.toLocalDateTime());
		}
		return u;
	}

	@Override
	public boolean existeCorreo(String correo, int idExcluir) {
		
		boolean existe = false;

		String sql="SELECT COUNT(id_usuario) FROM usuarios WHERE correo = ? AND id_usuario <> ?";
		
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

	@Override
	public boolean existeUsuario(String usuario) {

		boolean existe = false;

		String sql = "SELECT COUNT(id_usuario) FROM usuarios WHERE usuario = ?";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setString(1, usuario);
			try (ResultSet rs = psm.executeQuery()) {
				if (rs.next()) {
					existe = rs.getInt(1) > 0;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return existe;
	}

	@Override
	public int registrarUsuario(Usuario usuario) {

		int value = 0;

		// SHA2 igual que sp_login, si no la clave guardada nunca coincidiria al iniciar sesion
		String sql = "INSERT INTO usuarios (usuario, clave, nombres, apellidos, correo, id_rol) "
				+ "VALUES (?, SHA2(?, 256), ?, ?, ?, (SELECT id_rol FROM roles WHERE nombre = ?))";

		try (Connection cn = MySQLConnection.getConnection();
				PreparedStatement psm = cn.prepareStatement(sql);) {

			psm.setString(1, usuario.getUsuario());
			psm.setString(2, usuario.getClave());
			psm.setString(3, usuario.getNombres());
			psm.setString(4, usuario.getApellidos());
			psm.setString(5, usuario.getCorreo());
			psm.setString(6, usuario.getRol().getNombre());
			value = psm.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return value;
	}

}
