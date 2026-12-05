package entidad;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import util.enums.EstadoBoleteria;

public class Evento {
	private int id;
	private int idCategoria;
	private int idUsuario;
	
	private String nombre;
	private String descripcion;
	private String lugar;
	private String direccion;
	private LocalDateTime fechaEvento;
	private String imagen;
	private EstadoBoleteria estado;
	private LocalDateTime fechaRegistro;

	// No son columnas de la tabla: los calcula la consulta de la cartelera (buscarEventosPublicados)
	// para la tarjeta. En las demas consultas quedan vacios.
	private String nombreCategoria;
	private BigDecimal precioDesde;
	private int stockDisponible;

	// Por debajo de este numero de entradas, la tarjeta avisa "Ultimas entradas"
	private static final int LIMITE_ULTIMAS_ENTRADAS = 20;

	public String getNombreCategoria() {
		return nombreCategoria;
	}

	public void setNombreCategoria(String nombreCategoria) {
		this.nombreCategoria = nombreCategoria;
	}

	public BigDecimal getPrecioDesde() {
		return precioDesde;
	}

	public void setPrecioDesde(BigDecimal precioDesde) {
		this.precioDesde = precioDesde;
	}

	public int getStockDisponible() {
		return stockDisponible;
	}

	public void setStockDisponible(int stockDisponible) {
		this.stockDisponible = stockDisponible;
	}

	public boolean isTieneEntradas() {
		return precioDesde != null;
	}

	public boolean isAgotado() {
		return precioDesde != null && stockDisponible == 0;
	}

	public boolean isUltimasEntradas() {
		return stockDisponible > 0 && stockDisponible <= LIMITE_ULTIMAS_ENTRADAS;
	}

	public boolean isGratis() {
		return precioDesde != null && precioDesde.signum() == 0;
	}

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getIdCategoria() {
		return idCategoria;
	}
	public void setIdCategoria(int idCategoria) {
		this.idCategoria = idCategoria;
	}
	public int getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public String getLugar() {
		return lugar;
	}
	public void setLugar(String lugar) {
		this.lugar = lugar;
	}
	public String getDireccion() {
		return direccion;
	}
	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}
	public LocalDateTime getFechaEvento() {
		return fechaEvento;
	}
	public void setFechaEvento(LocalDateTime fechaEvento) {
		this.fechaEvento = fechaEvento;
	}
	public String getImagen() {
		return imagen;
	}
	public void setImagen(String imagen) {
		this.imagen = imagen;
	}	
	public EstadoBoleteria getEstado() {
		return estado;
	}
	public void setEstado(EstadoBoleteria estado) {
		this.estado = estado;
	}
	public LocalDateTime getFechaRegistro() {
		return fechaRegistro;
	}
	public void setFechaRegistro(LocalDateTime fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}	
}
