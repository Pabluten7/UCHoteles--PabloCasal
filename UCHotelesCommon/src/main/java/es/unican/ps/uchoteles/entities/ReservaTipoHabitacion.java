package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

@SuppressWarnings("serial")
public class ReservaTipoHabitacion implements Serializable {

	private Integer id;
	private int numHabitaciones;
	private double precioPorNoche;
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
