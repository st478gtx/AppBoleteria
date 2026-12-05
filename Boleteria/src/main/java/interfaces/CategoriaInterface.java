package interfaces;

import java.util.List;

import entidad.Categoria;

public interface CategoriaInterface {
	
	int registrarCategoria(Categoria categoria);
	
	List<Categoria> listarCategoria();
	
	Categoria obtenerCategoria(int idCategoria);
	
	int actualizarCategoria (Categoria categoria);
	
	int eliminarCategoria(int idCategoria);

	// nombre es UNIQUE en la tabla: se revisa antes para dar un mensaje claro en vez de un error SQL
	boolean existeNombre(String nombre, int idExcluir);
	
}
