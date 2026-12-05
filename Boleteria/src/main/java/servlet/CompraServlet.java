package servlet;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.DetalleOrden;
import entidad.Orden;
import entidad.Ticket;
import entidad.Usuario;
import interfaces.DetalleOrdenInterface;
import interfaces.EventoInterface;
import interfaces.OrdenInterface;
import interfaces.TicketInterface;
import util.SesionProject;

@WebServlet("/CompraServlet")
public class CompraServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private static final int MAXIMO_POR_ZONA = 10;

	// Con año, a diferencia de EventoServlet: el historial mezcla compras de distintos años
	private static final DateTimeFormatter FORMATO_FECHA =
			DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", new Locale("es", "PE"));

	private DAOFactory fabrica = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
	private OrdenInterface ordenes = fabrica.getOrden();
	private DetalleOrdenInterface detalles = fabrica.getDetalleOrden();
	private TicketInterface tickets = fabrica.getTicket();
	private EventoInterface eventos = fabrica.getEvento();

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		Usuario usuario = SesionProject.getUsuario(request);
		if (usuario == null) {
			response.sendRedirect("login.jsp");
			return;
		}

		String type = request.getParameter("type");
		if ("comprar".equals(type) && "POST".equals(request.getMethod())) {
			comprar(request, response, usuario);
		} else if ("confirmacion".equals(type)) {
			mostrarOrden(request, response, usuario, false);
		} else if ("detalle".equals(type)) {
			mostrarOrden(request, response, usuario, true);
		} else if ("misCompras".equals(type)) {
			misCompras(request, response, usuario);
		} else {
			response.sendRedirect("EventoServlet?type=listar");
		}
	}

	private void comprar(HttpServletRequest request, HttpServletResponse response, Usuario usuario) throws ServletException, IOException {
		String idEvento = request.getParameter("idEvento");
		String[] idsTicket = request.getParameterValues("idTicket");
		String[] cantidades = request.getParameterValues("cantidad");

		if (idsTicket == null || cantidades == null || idsTicket.length != cantidades.length) {
			volverAlEvento(request, response, idEvento, "Elige al menos una entrada");
			return;
		}

		List<DetalleOrden> pedido = new ArrayList<>();
		for (int i = 0; i < idsTicket.length; i++) {
			int idTicket;
			int cantidad;
			try {
				idTicket = Integer.parseInt(idsTicket[i]);
				cantidad = Integer.parseInt(cantidades[i].trim());
			} catch (NumberFormatException e) {
				volverAlEvento(request, response, idEvento, "Las cantidades deben ser números");
				return;
			}

			if (cantidad < 0 || cantidad > MAXIMO_POR_ZONA) {
				volverAlEvento(request, response, idEvento,
						"Puedes comprar entre 0 y " + MAXIMO_POR_ZONA + " entradas por zona");
				return;
			}
			if (cantidad == 0) {
				continue;
			}

			DetalleOrden detalle = new DetalleOrden();
			detalle.setIdTicket(idTicket);
			detalle.setCantidad(cantidad);
			pedido.add(detalle);
		}

		if (pedido.isEmpty()) {
			volverAlEvento(request, response, idEvento, "Elige al menos una entrada");
			return;
		}

		int idOrden = ordenes.registrarCompra(usuario.getId(), pedido);
		if (idOrden == 0) {
			volverAlEvento(request, response, idEvento,
					"No quedan suficientes entradas en alguna zona. Revisa las cantidades e inténtalo de nuevo");
			return;
		}

		// Redirect y no forward: si la persona recarga la confirmacion, no vuelve a comprar
		response.sendRedirect("CompraServlet?type=confirmacion&id=" + idOrden);
	}

	private void misCompras(HttpServletRequest request, HttpServletResponse response, Usuario usuario) throws ServletException, IOException {
		request.setAttribute("ordenes", ordenes.listarOrdenesPorUsuario(usuario.getId()));
		request.setAttribute("formatoFecha", FORMATO_FECHA);
		request.getRequestDispatcher("mis-compras.jsp").forward(request, response);
	}

	// La confirmacion tras comprar y el detalle desde Mis compras muestran lo mismo; solo cambian el titulo y el boton
	private void mostrarOrden(HttpServletRequest request, HttpServletResponse response, Usuario usuario, boolean desdeMisCompras)
			throws ServletException, IOException {
		String volver = desdeMisCompras ? "CompraServlet?type=misCompras" : "EventoServlet?type=listar";

		int idOrden;
		try {
			idOrden = Integer.parseInt(request.getParameter("id"));
		} catch (NumberFormatException e) {
			response.sendRedirect(volver);
			return;
		}

		Orden orden = ordenes.obtenerOrden(idOrden);
		// Sin este control, cambiando el id en la URL se veria la compra de otra persona
		if (orden == null || orden.getIdUsuario() != usuario.getId()) {
			response.sendRedirect(volver);
			return;
		}

		List<DetalleOrden> lineas = detalles.listarDetallePorOrden(orden.getId());
		Map<Integer, Ticket> ticketsPorId = new HashMap<>();
		for (DetalleOrden linea : lineas) {
			ticketsPorId.put(linea.getIdTicket(), tickets.obtenerTicket(linea.getIdTicket()));
		}

		if (!lineas.isEmpty()) {
			int idEvento = ticketsPorId.get(lineas.get(0).getIdTicket()).getIdEvento();
			request.setAttribute("evento", eventos.obtenerEvento(idEvento));
		}
		request.setAttribute("orden", orden);
		request.setAttribute("lineas", lineas);
		request.setAttribute("ticketsPorId", ticketsPorId);
		request.setAttribute("desdeMisCompras", desdeMisCompras);
		request.setAttribute("formatoFecha", FORMATO_FECHA);
		request.getRequestDispatcher("compra-confirmada.jsp").forward(request, response);
	}

	private void volverAlEvento(HttpServletRequest request, HttpServletResponse response, String idEvento, String mensaje)
			throws ServletException, IOException {
		request.setAttribute("mensaje", mensaje);
		// Forward al servlet de eventos para que recargue el detalle con el stock actualizado
		request.getRequestDispatcher("EventoServlet?type=detalle&id=" + idEvento).forward(request, response);
	}
}
