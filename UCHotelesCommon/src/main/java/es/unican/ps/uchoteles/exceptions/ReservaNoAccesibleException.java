package es.unican.ps.uchoteles.exceptions;

@SuppressWarnings("serial")
public class ReservaNoAccesibleException extends Exception {

	public ReservaNoAccesibleException() {
		super("Reserva no accesible");
	}
}
