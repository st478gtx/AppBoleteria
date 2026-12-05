package interfaces;

import java.util.List;

import entidad.Evento;

public interface EventoInterface {
	
	int registrarEvento(Evento evento);
	
	List<Evento> listarEvento();

	List<Evento> listarEventosPublicados();

	Evento obtenerEvento(int id);
	
	int actualizarEvento (Evento evento);
	
	int eliminarEvento(int idEvento);
}
