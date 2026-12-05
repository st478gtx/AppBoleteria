package servlet.admin;

import java.io.IOException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.Trabajador;
import filtro.AdminFiltro;
import interfaces.TrabajadorInterface;
import interfaces.UsuarioInterface;
import util.SesionProject;

@WebServlet("/admin/trabajadores")
public class TrabajadorAdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Mismos largos que las columnas de usuarios
	private static final int USUARIO_MAXIMO = 30;
	private static final int NOMBRES_MAXIMO = 50;
	private static final int APELLIDOS_MAXIMO = 50;
	private static final int CORREO_MAXIMO = 80;
	private static final int CARGO_MAXIMO = 50;
	// Igual que en el registro: sp_login recibe la clave como VARCHAR(50)
	private static final int CLAVE_MINIMA = 8;
	private static final int CLAVE_MAXIMA = 50;

	private static final Pattern FORMATO_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	// Sin espacios: al iniciar sesion se escribe tal cual
	private static final Pattern FORMATO_USUARIO = Pattern.compile("^\\S+$");

	private DAOFactory fabrica = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
	private TrabajadorInterface trabajadores = fabrica.getTrabajador();
	private UsuarioInterface usuarios = fabrica.getUsuario();

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		// AdminFiltro tambien deja pasar al TRABAJADOR; administrar trabajadores es solo del administrador
		if (!AdminFiltro.esAdministrador(SesionProject.getUsuario(request))) {
			response.sendRedirect(request.getContextPath() + "/admin/eventos");
			return;
		}

		String type = request.getParameter("type");
		boolean esPost = "POST".equals(request.getMethod());

		if ("guardar".equals(type) && esPost) {
			guardar(request, response);
		} else if ("cambiarEstado".equals(type) && esPost) {
			cambiarEstado(request, response);
		} else if ("editar".equals(type)) {
			mostrar(request, response, trabajadores.obtenerTrabajador(leerId(request)), null);
		} else {
			mostrar(request, response, null, null);
		}
	}

	private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int id = leerId(request);

		Trabajador trabajador;
		if (id > 0) {
			// Se parte del guardado: conserva el usuario y el estado, que el formulario de edicion no cambia
			trabajador = trabajadores.obtenerTrabajador(id);
			if (trabajador == null) {
				volverALista(request, response, null);
				return;
			}
		} else {
			trabajador = new Trabajador();
			trabajador.setUsuario(limpiar(request.getParameter("usuario")));
			trabajador.setEstado(true);
		}

		String clave = request.getParameter("clave");
		trabajador.setNombre(limpiar(request.getParameter("nombres")));
		trabajador.setApellido(limpiar(request.getParameter("apellidos")));
		trabajador.setEmail(limpiar(request.getParameter("correo")));
		trabajador.setCargo(limpiar(request.getParameter("cargo")));

		String error = validar(trabajador, id, clave);
		if (error != null) {
			mostrar(request, response, trabajador, error);
			return;
		}

		// Al editar, una clave vacia se manda como null y el UPDATE conserva la actual (COALESCE)
		boolean cambiaClave = clave != null && !clave.isEmpty();
		trabajador.setPassword(cambiaClave ? clave : null);

		int filas = id > 0 ? trabajadores.actualizarTrabajador(trabajador) : trabajadores.registrarTrabajador(trabajador);
		if (filas == 0) {
			mostrar(request, response, trabajador, "No se pudo guardar, inténtalo de nuevo");
			return;
		}

		volverALista(request, response, "guardado");
	}

	private String validar(Trabajador trabajador, int id, String clave) {
		boolean esNuevo = id == 0;
		boolean hayClave = clave != null && !clave.isEmpty();

		if (trabajador.getUsuario().isEmpty() || trabajador.getNombre().isEmpty()
				|| trabajador.getApellido().isEmpty() || trabajador.getEmail().isEmpty()) {
			return "Completa usuario, nombres, apellidos y correo";
		}
		if (esNuevo && !hayClave) {
			return "Escribe una contraseña para el nuevo trabajador";
		}
		if (trabajador.getUsuario().length() > USUARIO_MAXIMO || trabajador.getNombre().length() > NOMBRES_MAXIMO
				|| trabajador.getApellido().length() > APELLIDOS_MAXIMO || trabajador.getEmail().length() > CORREO_MAXIMO
				|| trabajador.getCargo().length() > CARGO_MAXIMO) {
			return "Algún campo es demasiado largo";
		}
		if (!FORMATO_USUARIO.matcher(trabajador.getUsuario()).matches()) {
			return "El usuario no puede tener espacios";
		}
		if (!FORMATO_CORREO.matcher(trabajador.getEmail()).matches()) {
			return "Escribe un correo válido";
		}
		if (hayClave && (clave.length() < CLAVE_MINIMA || clave.length() > CLAVE_MAXIMA)) {
			return "La contraseña debe tener entre " + CLAVE_MINIMA + " y " + CLAVE_MAXIMA + " caracteres";
		}
		// El usuario solo se elige al crear; despues no se cambia
		if (esNuevo && usuarios.existeUsuario(trabajador.getUsuario())) {
			return "Ese usuario ya está en uso";
		}
		if (trabajadores.existeCorreo(trabajador.getEmail(), id)) {
			return "Ese correo ya lo usa otra cuenta";
		}
		return null;
	}

	// Se desactiva en vez de eliminar: sus eventos creados apuntan a el. Desactivado, sp_login ya no lo deja entrar
	private void cambiarEstado(HttpServletRequest request, HttpServletResponse response) throws IOException {
		Trabajador trabajador = trabajadores.obtenerTrabajador(leerId(request));
		if (trabajador != null) {
			trabajador.setEstado(!trabajador.isEstado());
			// password null: la clave no se toca
			trabajador.setPassword(null);
			trabajadores.actualizarTrabajador(trabajador);
		}
		volverALista(request, response, "estado");
	}

	private void mostrar(HttpServletRequest request, HttpServletResponse response, Trabajador enEdicion, String mensaje)
			throws ServletException, IOException {
		request.setAttribute("trabajadores", trabajadores.listarTrabajador());
		request.setAttribute("enEdicion", enEdicion);
		request.setAttribute("mensaje", mensaje);
		request.setAttribute("seccion", "trabajadores");
		request.getRequestDispatcher("/WEB-INF/admin/trabajadores.jsp").forward(request, response);
	}

	// Redirect tras un POST: recargar la pagina no repite el cambio
	private void volverALista(HttpServletRequest request, HttpServletResponse response, String aviso) throws IOException {
		String url = request.getContextPath() + "/admin/trabajadores";
		if (aviso != null) {
			url += "?aviso=" + aviso;
		}
		response.sendRedirect(url);
	}

	private int leerId(HttpServletRequest request) {
		try {
			return Integer.parseInt(request.getParameter("id"));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private String limpiar(String valor) {
		if (valor == null) {
			return "";
		}
		return valor.trim();
	}
}
