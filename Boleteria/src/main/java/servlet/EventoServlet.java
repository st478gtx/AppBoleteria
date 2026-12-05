package servlet;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.Evento;
import interfaces.EventoInterface;
import interfaces.TicketInterface;
import util.enums.EstadoBoleteria;

@WebServlet("/EventoServlet")
public class EventoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// JSTL fmt:formatDate solo entiende java.util.Date, no LocalDateTime; la JSP usa este formato con .format()
	private static final DateTimeFormatter FORMATO_FECHA =
			DateTimeFormatter.ofPattern("EEEE d 'de' MMMM, h:mm a", new Locale("es", "PE"));

	private DAOFactory fabrica = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
	private EventoInterface eventos = fabrica.getEvento();
	private TicketInterface tickets = fabrica.getTicket();

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String type = request.getParameter("type");
		if (type == null) {
			type = "";
		}

		switch (type) {
		case "detalle":
			detalle(request, response);
			break;
		default:
			listar(request, response);
		}
	}

	private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String texto = request.getParameter("q");
		String fecha = request.getParameter("fecha");
		String ubicacion = request.getParameter("ubicacion");
		String precio = request.getParameter("precio");

		int idCategoria = 0;
		try {
			idCategoria = Integer.parseInt(request.getParameter("categoria"));
		} catch (NumberFormatException e) {
			// Sin categoria o con un valor raro en la URL: se busca en todas
		}

		boolean hayFiltros = !vacio(texto) || !vacio(fecha) || !vacio(ubicacion) || !vacio(precio) || idCategoria > 0;

		request.setAttribute("eventos", eventos.buscarEventosPublicados(texto, fecha, ubicacion, precio, idCategoria));
		request.setAttribute("hayFiltros", hayFiltros);
		request.setAttribute("formatoFecha", FORMATO_FECHA);
		request.getRequestDispatcher("eventos.jsp").forward(request, response);
	}

	private void detalle(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int id;
		try {
			id = Integer.parseInt(request.getParameter("id"));
		} catch (NumberFormatException e) {
			response.sendRedirect("EventoServlet?type=listar");
			return;
		}

		Evento evento = eventos.obtenerEvento(id);
		// Sin este control, cambiando el id en la URL se podria ver un borrador que el admin aun no publica
		if (evento == null || evento.getEstado() != EstadoBoleteria.PUBLICADO) {
			response.sendRedirect("EventoServlet?type=listar");
			return;
		}

		request.setAttribute("evento", evento);
		request.setAttribute("tickets", tickets.listarTicketsPorEvento(id));
		request.setAttribute("formatoFecha", FORMATO_FECHA);
		request.getRequestDispatcher("evento-detalle.jsp").forward(request, response);
	}

	private boolean vacio(String valor) {
		return valor == null || valor.isBlank();
	}
}
