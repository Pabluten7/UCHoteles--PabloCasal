package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.*;

/** Entidad JPA con una línea de la reserva: cuántas habitaciones de un tipo y a qué precio (tabla ReservasTipoHabitacion) */
@SuppressWarnings("serial")
@Entity
@Table(name = "ReservasTipoHabitacion")
public class ReservaTipoHabitacion implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Column(name = "numHab")
	private int numHabitaciones;
	@Column(name = "precio")
	private double precioPorNoche;
	@ManyToOne(optional = false)
	@JoinColumn(name = "Habitacion_FK", nullable = false)
	private Habitacion habitacion;

	/** Constructor vacío que necesita JPA */
	public ReservaTipoHabitacion() {
	}

	/** Crea una línea sin precio. Es la que manda la web al seleccionar */
	public ReservaTipoHabitacion(Habitacion habitacion, int numHabitaciones) {
		this.habitacion = habitacion;
		this.numHabitaciones = numHabitaciones;
	}

	/** Crea una línea con el precio del momento de reservar, para que no cambie después */
	public ReservaTipoHabitacion(Habitacion habitacion, int numHabitaciones, double precioPorNoche) {
		this.habitacion = habitacion;
		this.numHabitaciones = numHabitaciones;
		this.precioPorNoche = precioPorNoche;
	}

	/** Getters y setters. Los usan JPA, la capa de negocio y las vistas JSF */
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getNumHabitaciones() {
		return numHabitaciones;
	}

	public void setNumHabitaciones(int numHabitaciones) {
		this.numHabitaciones = numHabitaciones;
	}

	public double getPrecioPorNoche() {
		return precioPorNoche;
	}

	public void setPrecioPorNoche(double precioPorNoche) {
		this.precioPorNoche = precioPorNoche;
	}

	public Habitacion getHabitacion() {
		return habitacion;
	}

	public void setHabitacion(Habitacion habitacion) {
		this.habitacion = habitacion;
	}
}
