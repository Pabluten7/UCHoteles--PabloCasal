package es.unican.ps.uchoteles.exceptions;

@SuppressWarnings("serial")
public class OperacionNoValidaException extends Exception {

	private final String motivo;

	public OperacionNoValidaException(String motivo) {
		super("Operación no válida: " + motivo);
		this.motivo = motivo;
	}

	public String getMotivo() {
		return motivo;
	}
}
