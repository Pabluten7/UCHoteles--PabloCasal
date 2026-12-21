package es.unican.ps.uchoteles.exceptions;

/** La lanza GestionReservas al cancelar si faltan menos de 2 días para la entrada (S17) */
@SuppressWarnings("serial")
public class LimiteCancelacionException extends Exception {

	/** Crea la excepción con el mensaje de la especificación */
	public LimiteCancelacionException() {
		super("Límite de cancelación de reserva sobrepasado");
	}
}
