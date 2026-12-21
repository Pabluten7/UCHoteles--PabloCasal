package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

/** Tipo de datos (no se guarda en la base de datos) con un tipo de habitación y cuántas quedan libres en unas fechas. Lo devuelve ProcesoReserva a la web */
@SuppressWarnings("serial")
public class DisponibilidadHabitacion implements Serializable {

	private Habitacion habitacion;
	private int libres;

	/** Constructor vacío */
	public DisponibilidadHabitacion() {
	}

	/** Crea la disponibilidad de una habitación con sus libres */
	public DisponibilidadHabitacion(Habitacion habitacion, int libres) {
		this.habitacion = habitacion;
		this.libres = libres;
	}

	/** Getters y setters */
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
