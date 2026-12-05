package interfaces;

import java.util.List;

import entidad.DetalleOrden;

public interface DetalleOrdenInterface {
	
	int registrarDetalleOrden(DetalleOrden detalleOrden);
	
	List<DetalleOrden> listarDetalleOrden();

	List<DetalleOrden> listarDetallePorOrden(int idOrden);

	DetalleOrden obtenerDetalleOrden(int idDetalleOrden);
	
	int actualizarDetalleOrden (DetalleOrden detalleOrden);
	
	int eliminarDetalleOrden(int idDetalleOrden);
}
