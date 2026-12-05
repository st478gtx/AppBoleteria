package servlet.admin;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DAOFactory;
import entidad.Categoria;
import entidad.Evento;
import entidad.Ticket;
import entidad.Usuario;
import interfaces.CategoriaInterface;
import interfaces.EventoInterface;
import interfaces.TicketInterface;
import util.SesionProject;
import util.enums.EstadoBoleteria;

// ADMINISTRADOR y TRABAJADOR entran: AdminFiltro ya reviso el rol antes de llegar aqui
@WebServlet("/admin/eventos")
public class EventoAdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Mismos largos que las columnas de eventos y tickets
	private static final int NOMBRE_MAXIMO = 150;
	private static final int LUGAR_MAXIMO = 150;
	private static final int DIRECCION_MAXIMO = 255;
	private static final int TICKET_NOMBRE_MAXIMO = 100;
	private static final int TICKET_DESCRIPCION_MAXIMO = 255;
	// DECIMAL(10,2): 8 digitos enteros y 2 decimales
	private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("99999999.99");

	private static final String CARPETA_IMAGENES = "/img/banner/";

	// El input datetime-local manda y espera exactamente este formato
	private static final DateTimeFormatter FORMATO_FORMULARIO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
	private static final DateTimeFormatter FORMATO_LISTA =
			DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", new Locale("es", "PE"));

	private DAOFactory fabrica = DAOFactory.getDaoFactory(DAOFactory.MYSQL);
	private EventoInterface eventos = fabrica.getEvento();
	private TicketInterface tickets = fabrica.getTicket();
	private CategoriaInterface categorias = fabrica.getCategoria();

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String type = request.getParameter("type");
		boolean esPost = "POST".equals(request.getMethod());

		if ("guardar".equals(type) && esPost) {
			guardar(request, response);
		} else if ("guardarTicket".equals(type) && esPost) {
			guardarTicket(request, response);
		} else if ("estadoTicket".equals(type) && esPost) {
			cambiarEstadoTicket(request, response);
		} else if ("nuevo".equals(type)) {
			mostrarFormulario(request, response, null, null, null, null);
		} else if ("editar".equals(type)) {
			editar(request, response);
		} else {
			listar(request, response);
		}
	}

	private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Map<Integer, String> nombresCategoria = new HashMap<>();
		for (Categoria categoria : categorias.listarCategoria()) {
			nombresCategoria.put(categoria.getId(), categoria.getNombre());
		}

		request.setAttribute("eventos", eventos.listarEvento());
		request.setAttribute("nombresCategoria", nombresCategoria);
		request.setAttribute("formatoFecha", FORMATO_LISTA);
		request.setAttribute("seccion", "eventos");
		request.getRequestDispatcher("/WEB-INF/admin/eventos.jsp").forward(request, response);
	}

	private void editar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Evento evento = eventos.obtenerEvento(leerEntero(request.getParameter("id")));
		if (evento == null) {
			volverALista(request, response);
			return;
		}

		Ticket ticketEnEdicion = null;
		String idTicket = request.getParameter("ticket");
		if (idTicket != null) {
			ticketEnEdicion = ticketDelEvento(leerEntero(idTicket), evento.getId());
		}

		mostrarFormulario(request, response, evento, ticketEnEdicion, null, null);
	}

	private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int id = leerEntero(request.getParameter("id"));

		Evento evento;
		int idCategoriaActual = 0;
		if (id > 0) {
			// Se parte del guardado para conservar quien lo creo y la fecha de registro
			evento = eventos.obtenerEvento(id);
			if (evento == null) {
				volverALista(request, response);
				return;
			}
			idCategoriaActual = evento.getIdCategoria();
		} else {
			Usuario creador = SesionProject.getUsuario(request);
			evento = new Evento();
			evento.setIdUsuario(creador.getId());
			// Un evento nuevo empieza en borrador: primero se le agregan las entradas y luego se publica
			evento.setEstado(EstadoBoleteria.BORRADOR);
		}

		String nombre = limpiar(request.getParameter("nombre"));
		String lugar = limpiar(request.getParameter("lugar"));
		String direccion = limpiar(request.getParameter("direccion"));
		String descripcion = limpiar(request.getParameter("descripcion"));
		String imagen = limpiar(request.getParameter("imagen"));
		int idCategoria = leerEntero(request.getParameter("idCategoria"));
		LocalDateTime fecha = leerFecha(request.getParameter("fechaEvento"));

		evento.setNombre(nombre);
		evento.setLugar(lugar);
		evento.setDireccion(direccion);
		evento.setDescripcion(descripcion);
		evento.setImagen(imagen.isEmpty() ? null : imagen);
		evento.setIdCategoria(idCategoria);
		evento.setFechaEvento(fecha);

		if (id > 0) {
			try {
				evento.setEstado(EstadoBoleteria.valueOf(request.getParameter("estado")));
			} catch (IllegalArgumentException | NullPointerException e) {
				// Valor raro en el formulario: se queda con el estado que ya tenia
			}
		}

		String error = validarEvento(evento, id, idCategoriaActual);
		if (error != null) {
			mostrarFormulario(request, response, evento, null, error, null);
			return;
		}

		if (id > 0) {
			if (eventos.actualizarEvento(evento) == 0) {
				mostrarFormulario(request, response, evento, null, "No se pudo guardar, inténtalo de nuevo", null);
				return;
			}
		} else {
			id = eventos.registrarEvento(evento);
			if (id == 0) {
				mostrarFormulario(request, response, evento, null, "No se pudo crear el evento, inténtalo de nuevo", null);
				return;
			}
		}

		irAlEvento(request, response, id, "guardado");
	}

	private String validarEvento(Evento evento, int id, int idCategoriaActual) {
		if (evento.getNombre().isEmpty() || evento.getLugar().isEmpty() || evento.getFechaEvento() == null) {
			return "Completa el nombre, el lugar y la fecha";
		}
		if (evento.getNombre().length() > NOMBRE_MAXIMO || evento.getLugar().length() > LUGAR_MAXIMO
				|| evento.getDireccion().length() > DIRECCION_MAXIMO) {
			return "El nombre, el lugar o la dirección son demasiado largos";
		}

		Categoria categoria = categorias.obtenerCategoria(evento.getIdCategoria());
		if (categoria == null) {
			return "Elige una categoría";
		}
		// Una categoria desactivada no se puede elegir de nuevo, pero un evento que ya la tenia puede conservarla
		if (!categoria.isEstado() && categoria.getId() != idCategoriaActual) {
			return "Esa categoría está desactivada";
		}

		if (evento.getImagen() != null && !imagenesDisponibles().contains(evento.getImagen())) {
			return "Elige una imagen de la lista";
		}

		if (id == 0 && evento.getFechaEvento().isBefore(LocalDateTime.now())) {
			return "La fecha del evento ya pasó";
		}

		// Publicado sin entradas, el evento se veria en la cartelera pero nadie podria comprar
		if (evento.getEstado() == EstadoBoleteria.PUBLICADO && tickets.listarTicketsPorEvento(id).isEmpty()) {
			return "Agrega al menos una entrada activa antes de publicar el evento";
		}

		return null;
	}

	private void guardarTicket(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Evento evento = eventos.obtenerEvento(leerEntero(request.getParameter("idEvento")));
		if (evento == null) {
			volverALista(request, response);
			return;
		}

		int idTicket = leerEntero(request.getParameter("idTicket"));
		Ticket ticket;
		if (idTicket > 0) {
			ticket = ticketDelEvento(idTicket, evento.getId());
			if (ticket == null) {
				irAlEvento(request, response, evento.getId(), null);
				return;
			}
		} else {
			ticket = new Ticket();
			ticket.setIdEvento(evento.getId());
			ticket.setEstado(true);
		}

		String nombre = limpiar(request.getParameter("nombreTicket"));
		String descripcion = limpiar(request.getParameter("descripcionTicket"));
		BigDecimal precio = leerPrecio(request.getParameter("precio"));
		Integer stock = leerStock(request.getParameter("stock"));

		ticket.setNombre(nombre);
		ticket.setDescripcion(descripcion);

		String error = null;
		if (nombre.isEmpty()) {
			error = "Escribe el nombre de la zona";
		} else if (nombre.length() > TICKET_NOMBRE_MAXIMO || descripcion.length() > TICKET_DESCRIPCION_MAXIMO) {
			error = "El nombre o la descripción de la zona son demasiado largos";
		} else if (precio == null) {
			error = "El precio debe ser un número desde 0, con hasta 2 decimales";
		} else if (stock == null) {
			error = "El stock debe ser un número entero desde 0";
		} else if (tickets.existeNombreEnEvento(evento.getId(), nombre, idTicket)) {
			error = "Este evento ya tiene una zona con ese nombre";
		}

		if (error != null) {
			// El formulario de la zona se rellena con lo escrito (param), por eso basta con el mensaje
			mostrarFormulario(request, response, evento, ticket, null, error);
			return;
		}

		ticket.setPrecio(precio);
		ticket.setStock(stock);

		int filas = idTicket > 0 ? tickets.actualizarTicket(ticket) : tickets.registrarTicket(ticket);
		if (filas == 0) {
			mostrarFormulario(request, response, evento, ticket, null, "No se pudo guardar la zona, inténtalo de nuevo");
			return;
		}

		irAlEvento(request, response, evento.getId(), "ticket");
	}

	// Se desactiva en vez de eliminar: las ordenes ya vendidas apuntan a este ticket
	private void cambiarEstadoTicket(HttpServletRequest request, HttpServletResponse response) throws IOException {
		int idEvento = leerEntero(request.getParameter("idEvento"));
		Ticket ticket = ticketDelEvento(leerEntero(request.getParameter("idTicket")), idEvento);
		if (ticket != null) {
			ticket.setEstado(!ticket.isEstado());
			tickets.actualizarTicket(ticket);
		}
		irAlEvento(request, response, idEvento, "ticketEstado");
	}

	private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Evento evento,
			Ticket ticketEnEdicion, String mensaje, String mensajeTicket) throws ServletException, IOException {

		if (evento != null && evento.getId() > 0) {
			request.setAttribute("tickets", tickets.listarTodosPorEvento(evento.getId()));
		}
		request.setAttribute("evento", evento);
		request.setAttribute("ticketEnEdicion", ticketEnEdicion);
		request.setAttribute("categorias", categorias.listarCategoria());
		request.setAttribute("imagenes", imagenesDisponibles());
		request.setAttribute("estados", EstadoBoleteria.values());
		request.setAttribute("formatoFormulario", FORMATO_FORMULARIO);
		request.setAttribute("mensaje", mensaje);
		request.setAttribute("mensajeTicket", mensajeTicket);
		request.setAttribute("seccion", "eventos");
		request.getRequestDispatcher("/WEB-INF/admin/evento-form.jsp").forward(request, response);
	}

	// Solo se aceptan imagenes que existen en la carpeta: asi no se puede guardar cualquier ruta o URL
	private List<String> imagenesDisponibles() {
		List<String> imagenes = new ArrayList<>();
		Set<String> rutas = getServletContext().getResourcePaths(CARPETA_IMAGENES);
		if (rutas != null) {
			for (String ruta : rutas) {
				if (!ruta.endsWith("/")) {
					// Se guarda sin la barra inicial, como la usan las JSP publicas: contextPath + "/" + imagen
					imagenes.add(ruta.substring(1));
				}
			}
		}
		imagenes.sort(null);
		return imagenes;
	}

	private Ticket ticketDelEvento(int idTicket, int idEvento) {
		Ticket ticket = tickets.obtenerTicket(idTicket);
		// Sin este control, cambiando idEvento en el formulario se podria tocar la zona de otro evento
		if (ticket == null || ticket.getIdEvento() != idEvento) {
			return null;
		}
		return ticket;
	}

	private void irAlEvento(HttpServletRequest request, HttpServletResponse response, int idEvento, String aviso)
			throws IOException {
		String url = request.getContextPath() + "/admin/eventos?type=editar&id=" + idEvento;
		if (aviso != null) {
			url += "&aviso=" + aviso;
		}
		response.sendRedirect(url);
	}

	private void volverALista(HttpServletRequest request, HttpServletResponse response) throws IOException {
		response.sendRedirect(request.getContextPath() + "/admin/eventos");
	}

	private LocalDateTime leerFecha(String valor) {
		try {
			return LocalDateTime.parse(limpiar(valor), FORMATO_FORMULARIO);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private BigDecimal leerPrecio(String valor) {
		try {
			// Se acepta "12,50" ademas de "12.50": en Peru se escribe con coma
			BigDecimal precio = new BigDecimal(limpiar(valor).replace(',', '.'));
			if (precio.signum() < 0 || precio.compareTo(PRECIO_MAXIMO) > 0 || precio.scale() > 2) {
				return null;
			}
			return precio;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private Integer leerStock(String valor) {
		try {
			int stock = Integer.parseInt(limpiar(valor));
			return stock < 0 ? null : stock;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private int leerEntero(String valor) {
		try {
			return Integer.parseInt(limpiar(valor));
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
