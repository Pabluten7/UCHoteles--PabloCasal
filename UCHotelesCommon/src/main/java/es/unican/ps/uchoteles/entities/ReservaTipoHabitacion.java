package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.*;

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

	public ReservaTipoHabitacion() {
	}

	public ReservaTipoHabitacion(Habitacion habitacion, int numHabitaciones) {
		this.habitacion = habitacion;
		this.numHabitaciones = numHabitaciones;
	}

	public ReservaTipoHabitacion(Habitacion habitacion, int numHabitaciones, double precioPorNoche) {
		this.habitacion = habitacion;
		this.numHabitaciones = numHabitaciones;
		this.precioPorNoche = precioPorNoche;
	}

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
