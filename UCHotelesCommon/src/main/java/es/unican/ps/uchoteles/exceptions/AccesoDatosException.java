package es.unican.ps.uchoteles.exceptions;

/** Error al acceder a la base de datos. La lanza la capa DAO y la propagan negocio y web, que muestra "Error en acceso a datos" */
@SuppressWarnings("serial")
public class AccesoDatosException extends Exception {

	/** Crea la excepción con el mensaje de la especificación */
	public AccesoDatosException() {
		super("Error en acceso a datos");
	}

	/** Crea la excepción guardando el error original de JPA */
	public AccesoDatosException(Throwable causa) {
		super("Error en acceso a datos", causa);
	}
}
