package es.unican.ps.uchoteles.exceptions;

import es.unican.ps.uchoteles.entities.TipoHabitacion;

/** La lanza ProcesoReserva cuando no quedan bastantes habitaciones libres de un tipo */
@SuppressWarnings("serial")
public class HabitacionNoDisponibleException extends Exception {

	private final TipoHabitacion tipo;

	/** Crea la excepción con el tipo de habitación que no está disponible */
	public HabitacionNoDisponibleException(TipoHabitacion tipo) {
		super("Habitación de tipo " + tipo + " no disponible");
		this.tipo = tipo;
	}

	/** Tipo de habitación que no estaba disponible */
	public TipoHabitacion getTipo() {
		return tipo;
	}
}
