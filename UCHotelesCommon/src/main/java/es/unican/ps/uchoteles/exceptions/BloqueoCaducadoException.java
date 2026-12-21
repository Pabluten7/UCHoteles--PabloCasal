package es.unican.ps.uchoteles.exceptions;

/** La lanza ProcesoReserva al confirmar si han pasado más de 10 minutos desde la selección (S2) */
@SuppressWarnings("serial")
public class BloqueoCaducadoException extends Exception {

	/** Crea la excepción con el mensaje que ve el usuario */
	public BloqueoCaducadoException() {
		super("Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones");
	}
}
