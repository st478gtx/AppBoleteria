package interfaces;

import java.util.List;

import entidad.DetalleOrden;
import entidad.Orden;

public interface OrdenInterface {

	int registrarOrden(Orden orden);

	// Devuelve el id de la orden creada, o 0 si no se pudo comprar (sin stock, evento no disponible o error)
	int registrarCompra(int idUsuario, List<DetalleOrden> detalles);
	
	List<Orden> listarOrden();
	
	Orden obtenerOrden(int idOrden);
	
	int actualizarOrden (Orden orden);
	
	int eliminarOrden(int idOrden);
	
}
