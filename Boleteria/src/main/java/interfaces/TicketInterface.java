package interfaces;

import java.util.List;

import entidad.Ticket;

public interface TicketInterface {
	
	int registrarTicket(Ticket ticket);

	// Incluye los inactivos: es la lista que ve el administrador, no el publico
	List<Ticket> listarTodosPorEvento(int idEvento);

	// (id_evento, nombre) es UNIQUE en la tabla
	boolean existeNombreEnEvento(int idEvento, String nombre, int idExcluir);

	List<Ticket> listarTicket();

	List<Ticket> listarTicketsPorEvento(int idEvento);

	Ticket obtenerTicket(int idTicket);
	
	int actualizarTicket (Ticket ticket);
	
	int eliminarTicket(int idTicket);
}
