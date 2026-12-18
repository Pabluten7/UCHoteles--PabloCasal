package es.unican.ps.uchoteles.exceptions;

import es.unican.ps.uchoteles.entities.TipoHabitacion;

@SuppressWarnings("serial")
public class HabitacionNoDisponibleException extends Exception {

	private final TipoHabitacion tipo;

	public HabitacionNoDisponibleException(TipoHabitacion tipo) {
		super("Habitación de tipo " + tipo + " no disponible");
		this.tipo = tipo;
	}

	public TipoHabitacion getTipo() {
		return tipo;
	}
}
