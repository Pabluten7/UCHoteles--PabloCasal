package es.unican.ps.uchoteles.exceptions;

@SuppressWarnings("serial")
public class BloqueoCaducadoException extends Exception {

	public BloqueoCaducadoException() {
		super("Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones");
	}
}
