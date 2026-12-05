package filtro;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import entidad.Usuario;
import util.Constantes;
import util.SesionProject;

// Corre antes que cualquier servlet de /admin/: asi ninguno puede olvidarse de revisar el acceso
@WebFilter("/admin/*")
public class AdminFiltro extends HttpFilter {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		Usuario usuario = SesionProject.getUsuario(request);
		if (usuario == null) {
			response.sendRedirect(request.getContextPath() + "/login.jsp");
			return;
		}

		if (!esAdministrador(usuario) && !esTrabajador(usuario)) {
			response.sendRedirect(request.getContextPath() + "/index.jsp");
			return;
		}

		chain.doFilter(request, response);
	}

	public static boolean esAdministrador(Usuario usuario) {
		return tieneRol(usuario, Constantes.ROL_ADMINISTRADOR_STRING);
	}

	public static boolean esTrabajador(Usuario usuario) {
		return tieneRol(usuario, Constantes.ROL_TRABAJADOR_STRING);
	}

	private static boolean tieneRol(Usuario usuario, String rol) {
		return usuario != null && usuario.getRol() != null && rol.equals(usuario.getRol().getNombre());
	}
}
