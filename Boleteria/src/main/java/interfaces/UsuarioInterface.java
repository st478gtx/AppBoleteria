package interfaces;

import entidad.Usuario;

public interface UsuarioInterface {
	
	Usuario login (String usuario, String clave);
	
	int registrarAcceso(int idUsuario);
	
	Usuario obtenerUsuario(int idUsuario);
	
	int actualizarUsuario (Usuario usuario);
	
	int eliminarUsuario(int idUsuario);
	
	boolean existeCorreo(String correo, int idExcluir);

	boolean existeUsuario(String usuario);

	int registrarUsuario(Usuario usuario);
}
