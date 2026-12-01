package dao;

import interfaces.CategoriaInterface;
import interfaces.UsuarioInterface;
import modelo.CategoriaModel;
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

}
