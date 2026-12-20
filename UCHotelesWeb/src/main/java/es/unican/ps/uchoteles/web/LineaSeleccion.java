package es.unican.ps.uchoteles.web;

import java.io.Serializable;

import es.unican.ps.uchoteles.entities.DisponibilidadHabitacion;

/**
 * Fila de la tabla de disponibilidad: un tipo de habitación con sus habitaciones
 * libres y el número de habitaciones que el usuario quiere reservar.
 */
@SuppressWarnings("serial")
public class LineaSeleccion implements Serializable {

	private final DisponibilidadHabitacion disponibilidad;
	private int numHabitaciones;

	public LineaSeleccion(DisponibilidadHabitacion disponibilidad) {
		this.disponibilidad = disponibilidad;
	}

	public DisponibilidadHabitacion getDisponibilidad() {
		return disponibilidad;
	}

	public int getNumHabitaciones() {
		return numHabitaciones;
	}

	public void setNumHabitaciones(int numHabitaciones) {
		this.numHabitaciones = numHabitaciones;
	}
}
