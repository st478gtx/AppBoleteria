package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.Rol;
import entidad.Usuario;
import interfaces.UsuarioInterface;
import util.Constantes;
import util.SesionProject;

@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private static final int CLAVE_MINIMA = 8;
	// sp_login recibe la clave como VARCHAR(50): una mas larga se recortaria y nunca coincidiria
	private static final int CLAVE_MAXIMA = 50;

	private UsuarioInterface modelo = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getUsuario();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.sendRedirect("Registrarse-Login.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String nombres = limpiar(request.getParameter("nombres"));
		String apellidos = limpiar(request.getParameter("apellidos"));
		String usuario = limpiar(request.getParameter("usuario"));
		String correo = limpiar(request.getParameter("correo"));
		String clave = request.getParameter("clave");
		String confirmarClave = request.getParameter("confirmarClave");

		// El required del HTML se puede saltar desde el navegador; esta es la validacion que vale
		if (nombres.isEmpty() || apellidos.isEmpty() || usuario.isEmpty() || correo.isEmpty()
				|| clave == null || clave.isEmpty()) {
			volverAlRegistro(request, response, "Completa todos los campos");
			return;
		}

		if (clave.length() < CLAVE_MINIMA || clave.length() > CLAVE_MAXIMA) {
			volverAlRegistro(request, response,
					"La contraseña debe tener entre " + CLAVE_MINIMA + " y " + CLAVE_MAXIMA + " caracteres");
			return;
		}

		if (!clave.equals(confirmarClave)) {
			volverAlRegistro(request, response, "Las contraseñas no coinciden");
			return;
		}

		if (modelo.existeUsuario(usuario)) {
			volverAlRegistro(request, response, "Ese usuario ya está en uso");
			return;
		}

		// 0 porque al registrar todavia no hay un id propio que excluir
		if (modelo.existeCorreo(correo, 0)) {
			volverAlRegistro(request, response, "Ese correo ya está registrado");
			return;
		}

		Rol rol = new Rol();
		rol.setNombre(Constantes.ROL_USUARIO_STRING);

		Usuario nuevo = new Usuario();
		nuevo.setNombres(nombres);
		nuevo.setApellidos(apellidos);
		nuevo.setUsuario(usuario);
		nuevo.setCorreo(correo);
		nuevo.setClave(clave);
		nuevo.setRol(rol);

		if (modelo.registrarUsuario(nuevo) == 0) {
			volverAlRegistro(request, response, "No se pudo crear la cuenta, inténtalo de nuevo");
			return;
		}

		// login() trae id, rol y demas datos desde la BD, que es lo que la sesion necesita
		Usuario registrado = modelo.login(usuario, clave);
		if (registrado == null) {
			response.sendRedirect("login.jsp");
			return;
		}

		SesionProject.iniciar(request, registrado);
		response.sendRedirect("index.jsp");
	}

	private String limpiar(String valor) {
		if (valor == null) {
			return "";
		}
		return valor.trim();
	}

	private void volverAlRegistro(HttpServletRequest request, HttpServletResponse response, String mensaje)
			throws ServletException, IOException {
		request.setAttribute("mensaje", mensaje);
		request.getRequestDispatcher("Registrarse-Login.jsp").forward(request, response);
	}
}
