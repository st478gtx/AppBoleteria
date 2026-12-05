package interfaces;

import java.util.List;

import entidad.Evento;

public interface EventoInterface {
	
	int registrarEvento(Evento evento);
	
	List<Evento> listarEvento();

	List<Evento> listarEventosPublicados();

	// Los filtros vacios (null, "" o idCategoria 0) no se aplican.
	// fecha: hoy, manana, semana, mes. precio: gratis, 0-50, 50-100, 100+
	List<Evento> buscarEventosPublicados(String texto, String fecha, String ubicacion, String precio, int idCategoria);

	Evento obtenerEvento(int id);
	
	int actualizarEvento (Evento evento);
	
	int eliminarEvento(int idEvento);
}
