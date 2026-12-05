package servlet.admin;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.Categoria;
import filtro.AdminFiltro;
import interfaces.CategoriaInterface;
import util.SesionProject;

@WebServlet("/admin/categorias")
public class CategoriaAdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Mismos largos que las columnas de la tabla categorias
	private static final int NOMBRE_MAXIMO = 80;
	private static final int DESCRIPCION_MAXIMO = 255;

	private CategoriaInterface categorias = DAOFactory.getDaoFactory(DAOFactory.MYSQL).getCategoria();

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		// AdminFiltro ya dejo pasar a ADMINISTRADOR y TRABAJADOR; las categorias son solo del administrador
		if (!AdminFiltro.esAdministrador(SesionProject.getUsuario(request))) {
			response.sendRedirect(request.getContextPath() + "/index.jsp");
			return;
		}

		String type = request.getParameter("type");
		boolean esPost = "POST".equals(request.getMethod());

		if ("guardar".equals(type) && esPost) {
			guardar(request, response);
		} else if ("cambiarEstado".equals(type) && esPost) {
			cambiarEstado(request, response);
		} else if ("editar".equals(type)) {
			mostrar(request, response, categorias.obtenerCategoria(leerId(request)), null);
		} else {
			mostrar(request, response, null, null);
		}
	}

	private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int id = leerId(request);
		String nombre = limpiar(request.getParameter("nombre"));
		String descripcion = limpiar(request.getParameter("descripcion"));

		Categoria categoria;
		if (id > 0) {
			// Se parte de la guardada para no perder el estado, que este formulario no muestra
			categoria = categorias.obtenerCategoria(id);
			if (categoria == null) {
				volverALista(request, response, null);
				return;
			}
		} else {
			categoria = new Categoria();
			categoria.setEstado(true);
		}
		categoria.setNombre(nombre);
		categoria.setDescripcion(descripcion);

		if (nombre.isEmpty()) {
			mostrar(request, response, categoria, "Escribe un nombre");
			return;
		}
		if (nombre.length() > NOMBRE_MAXIMO || descripcion.length() > DESCRIPCION_MAXIMO) {
			mostrar(request, response, categoria, "El nombre o la descripción son demasiado largos");
			return;
		}
		if (categorias.existeNombre(nombre, id)) {
			mostrar(request, response, categoria, "Ya existe una categoría con ese nombre");
			return;
		}

		int filas = id > 0 ? categorias.actualizarCategoria(categoria) : categorias.registrarCategoria(categoria);
		if (filas == 0) {
			mostrar(request, response, categoria, "No se pudo guardar, inténtalo de nuevo");
			return;
		}

		volverALista(request, response, "guardado");
	}

	// Se desactiva en vez de eliminar: los eventos que ya usan la categoria seguirian apuntando a ella
	private void cambiarEstado(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Categoria categoria = categorias.obtenerCategoria(leerId(request));
		if (categoria != null) {
			categoria.setEstado(!categoria.isEstado());
			categorias.actualizarCategoria(categoria);
		}
		volverALista(request, response, "estado");
	}

	private void mostrar(HttpServletRequest request, HttpServletResponse response, Categoria enEdicion, String mensaje)
			throws ServletException, IOException {
		request.setAttribute("categorias", categorias.listarCategoria());
		request.setAttribute("enEdicion", enEdicion);
		request.setAttribute("mensaje", mensaje);
		request.setAttribute("seccion", "categorias");
		request.getRequestDispatcher("/WEB-INF/admin/categorias.jsp").forward(request, response);
	}

	// Redirect tras un POST: recargar la pagina no repite el cambio
	private void volverALista(HttpServletRequest request, HttpServletResponse response, String aviso) throws IOException {
		String url = request.getContextPath() + "/admin/categorias";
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
