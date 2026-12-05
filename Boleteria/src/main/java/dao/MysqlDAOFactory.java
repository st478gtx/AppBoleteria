package dao;

import interfaces.CategoriaInterface;
import interfaces.DetalleOrdenInterface;
import interfaces.EventoInterface;
import interfaces.OrdenInterface;
import interfaces.TicketInterface;
import interfaces.TrabajadorInterface;
import interfaces.UsuarioInterface;
import modelo.CategoriaModel;
import modelo.DetalleOrdenModel;
import modelo.EventoModel;
import modelo.OrdenModel;
import modelo.TicketModel;
import modelo.TrabajadorModel;
import modelo.UsuarioModel;

public class MysqlDAOFactory extends DAOFactory {

	@Override
	public CategoriaInterface getCategoria() {
		return new CategoriaModel();
	}

	@Override
	public UsuarioInterface getUsuario() {
		return new UsuarioModel();
	}

	@Override
	public EventoInterface getEvento() {
		return new EventoModel();
	}

	@Override
	public OrdenInterface getOrden() {
		return new OrdenModel();
	}

	@Override
	public TicketInterface getTicket() {
		return new TicketModel();
	}

	@Override
	public DetalleOrdenInterface getDetalleOrden() {
		return new DetalleOrdenModel();
	}

	@Override
	public TrabajadorInterface getTrabajador() {
		return new TrabajadorModel();
	}

}
