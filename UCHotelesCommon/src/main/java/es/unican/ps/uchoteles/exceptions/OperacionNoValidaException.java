package es.unican.ps.uchoteles.exceptions;

/** La lanza la capa de negocio cuando los datos no son válidos o los pasos van fuera de orden */
@SuppressWarnings("serial")
public class OperacionNoValidaException extends Exception {

	private final String motivo;

	/** Crea la excepción con el motivo, que se añade a "Operación no válida" */
	public OperacionNoValidaException(String motivo) {
		super("Operación no válida: " + motivo);
		this.motivo = motivo;
	}

	/** Motivo por el que la operación no es válida */
	public String getMotivo() {
		return motivo;
	}
}
