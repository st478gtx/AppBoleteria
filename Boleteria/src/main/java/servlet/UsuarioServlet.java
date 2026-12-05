package servlet;

import java.io.IOException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.Usuario;
import interfaces.UsuarioInterface;
import util.SesionProject;

@WebServlet("/UsuarioServlet")
public class UsuarioServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Mismos largos que las columnas de la tabla usuarios: uno mayor haria fallar el UPDATE
	private static final int NOMBRES_MAXIMO = 50;
	private static final int APELLIDOS_MAXIMO = 50;
	private static final int CORREO_MAXIMO = 80;

	// Basta con algo@algo.algo; validar correos al 100% con una expresion regular no es posible
	private static final Pattern FORMATO_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private UsuarioInterface usuarios = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getUsuario();

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		Usuario sesion = SesionProject.getUsuario(request);
		if (sesion == null) {
			response.sendRedirect("login.jsp");
			return;
		}

		String type = request.getParameter("type");
		if ("actualizar".equals(type) && "POST".equals(request.getMethod())) {
			actualizar(request, response, sesion);
		} else {
			misDatos(request, response, sesion);
		}
	}

	private void misDatos(HttpServletRequest request, HttpServletResponse response, Usuario sesion) throws ServletException, IOException {
		// Se lee de la BD y no de la sesion para mostrar siempre lo que esta guardado
		Usuario datos = usuarios.obtenerUsuario(sesion.getId());
		if (datos == null) {
			response.sendRedirect("index.jsp");
			return;
		}
		request.setAttribute("datos", datos);
		request.getRequestDispatcher("mis-datos.jsp").forward(request, response);
	}

	private void actualizar(HttpServletRequest request, HttpServletResponse response, Usuario sesion) throws ServletException, IOException {
		Usuario datos = usuarios.obtenerUsuario(sesion.getId());
		if (datos == null) {
			response.sendRedirect("index.jsp");
			return;
		}

		String nombres = limpiar(request.getParameter("nombres"));
		String apellidos = limpiar(request.getParameter("apellidos"));
		String correo = limpiar(request.getParameter("correo"));

		// Si algo falla, el formulario vuelve con lo que la persona escribio y no con lo guardado
		datos.setNombres(nombres);
		datos.setApellidos(apellidos);
		datos.setCorreo(correo);

		if (nombres.isEmpty() || apellidos.isEmpty() || correo.isEmpty()) {
			volverAlFormulario(request, response, datos, "Completa todos los campos");
			return;
		}

		if (nombres.length() > NOMBRES_MAXIMO || apellidos.length() > APELLIDOS_MAXIMO
				|| correo.length() > CORREO_MAXIMO) {
			volverAlFormulario(request, response, datos, "Algún campo es demasiado largo");
			return;
		}

		if (!FORMATO_CORREO.matcher(correo).matches()) {
			volverAlFormulario(request, response, datos, "Escribe un correo válido");
			return;
		}

		// Se excluye el propio id: conservar tu mismo correo no es un duplicado
		if (usuarios.existeCorreo(correo, sesion.getId())) {
			volverAlFormulario(request, response, datos, "Ese correo ya lo usa otra cuenta");
			return;
		}

		if (usuarios.actualizarUsuario(datos) == 0) {
			volverAlFormulario(request, response, datos, "No se pudieron guardar los cambios, inténtalo de nuevo");
			return;
		}

		// El menu muestra el nombre que esta en la sesion; sin esto seguiria mostrando el anterior
		Usuario actualizado = usuarios.obtenerUsuario(sesion.getId());
		if (actualizado != null) {
			SesionProject.actualziarUsuario(request, actualizado);
		}

		// Redirect y no forward: recargar la pagina no vuelve a enviar el formulario
		response.sendRedirect("UsuarioServlet?type=misdatos&guardado=1");
	}

	private String limpiar(String valor) {
		if (valor == null) {
			return "";
		}
		return valor.trim();
	}

	private void volverAlFormulario(HttpServletRequest request, HttpServletResponse response, Usuario datos, String mensaje)
			throws ServletException, IOException {
		request.setAttribute("datos", datos);
		request.setAttribute("mensaje", mensaje);
		request.getRequestDispatcher("mis-datos.jsp").forward(request, response);
	}
}
