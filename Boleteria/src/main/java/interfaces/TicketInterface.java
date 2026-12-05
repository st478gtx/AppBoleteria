package interfaces;

import java.util.List;

import entidad.Ticket;

public interface TicketInterface {
	
	int registrarTicket(Ticket ticket);
	
	List<Ticket> listarTicket();

	List<Ticket> listarTicketsPorEvento(int idEvento);

	Ticket obtenerTicket(int idTicket);
	
	int actualizarTicket (Ticket ticket);
	
	int eliminarTicket(int idTicket);
}
