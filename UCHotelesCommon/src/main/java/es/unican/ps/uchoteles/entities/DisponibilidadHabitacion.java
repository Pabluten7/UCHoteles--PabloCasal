package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

@SuppressWarnings("serial")
public class DisponibilidadHabitacion implements Serializable {

	private Habitacion habitacion;
	private int libres;

	public DisponibilidadHabitacion() {
	}

	public DisponibilidadHabitacion(Habitacion habitacion, int libres) {
		this.habitacion = habitacion;
		this.libres = libres;
	}

	public Habitacion getHabitacion() {
		return habitacion;
	}

	public void setHabitacion(Habitacion habitacion) {
		this.habitacion = habitacion;
	}

	public int getLibres() {
		return libres;
	}

	public void setLibres(int libres) {
		this.libres = libres;
	}
}
