package es.unican.ps.uchoteles.exceptions;

@SuppressWarnings("serial")
public class LimiteCancelacionException extends Exception {

	public LimiteCancelacionException() {
		super("Límite de cancelación de reserva sobrepasado");
	}
}
