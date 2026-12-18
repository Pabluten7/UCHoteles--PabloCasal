package es.unican.ps.uchoteles.exceptions;

@SuppressWarnings("serial")
public class AccesoDatosException extends Exception {

	public AccesoDatosException() {
		super("Error en acceso a datos");
	}

	public AccesoDatosException(Throwable causa) {
		super("Error en acceso a datos", causa);
	}
}
