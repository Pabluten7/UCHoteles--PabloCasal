package es.unican.ps.uchoteles.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@SuppressWarnings("serial")
@Entity
@Table(name = "Hoteles")
@NamedQueries({
	@NamedQuery(name = "Hotel.porNombre", query = "SELECT h FROM Hotel h WHERE h.nombre = :nombre"),
	@NamedQuery(name = "Hotel.porLocalidad", query = "SELECT h FROM Hotel h WHERE h.localidad = :localidad ORDER BY h.nombre"),
	@NamedQuery(name = "Hotel.todos", query = "SELECT h FROM Hotel h ORDER BY h.nombre")
})
/** Entidad JPA de un hotel con sus tipos de habitación (tabla Hoteles). Las consultas con nombre las usa HotelesDAO */
public class Hotel implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Column(name = "nombre", nullable = false, unique = true)
	private String nombre;
	@Column(name = "direcc")
	private String direccion;
	@Column(name = "localid")
	private String localidad;
	@Enumerated(EnumType.STRING)
	@Column(name = "categ")
	private Categoria categoria;
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "Hotel_FK")
	private List<Habitacion> habitaciones = new ArrayList<Habitacion>();

	/** Constructor vacío que necesita JPA */
	public Hotel() {
	}

	/** Crea un hotel sin habitaciones */
	public Hotel(String nombre, String direccion, String localidad, Categoria categoria) {
		this.nombre = nombre;
		this.direccion = direccion;
		this.localidad = localidad;
		this.categoria = categoria;
	}

	/** Devuelve la habitación de ese tipo, o null si el hotel no la tiene */
	public Habitacion habitacionDeTipo(TipoHabitacion tipo) {
		for (Habitacion h : habitaciones) {
			if (h.getTipo() == tipo) {
				return h;
			}
		}
		return null;
	}

	/** Getters y setters. Los usan JPA, la capa de negocio y las vistas JSF */
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getLocalidad() {
		return localidad;
	}

	public void setLocalidad(String localidad) {
		this.localidad = localidad;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public List<Habitacion> getHabitaciones() {
		return habitaciones;
	}

	public void setHabitaciones(List<Habitacion> habitaciones) {
		this.habitaciones = habitaciones;
	}
}
