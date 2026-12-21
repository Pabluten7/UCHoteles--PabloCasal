package es.unican.ps.uchoteles.exceptions;

/** La lanza GestionReservas si el DNI no es el del cliente de la reserva */
@SuppressWarnings("serial")
public class ReservaNoAccesibleException extends Exception {

	/** Crea la excepción con el mensaje de la especificación */
	public ReservaNoAccesibleException() {
		super("Reserva no accesible");
	}
}
