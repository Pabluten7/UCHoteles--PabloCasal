package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;

/** Interfaz de negocio del gerente para cambiar los tipos de habitación de un hotel (CU-08, CU-09 y CU-10). La implementa GestionHoteles */
public interface IGestionHoteles {

	/** Añade un tipo de habitación nuevo al hotel */
	public Hotel anhadirTipoHabitacion(String nombreHotel, Habitacion habitacion)
			throws OperacionNoValidaException, AccesoDatosException;
	/** Cambia el precio y las habitaciones disponibles de los tipos que ya tiene el hotel */
	public Hotel modificarHabitaciones(String nombreHotel, List<Habitacion> habitaciones)
			throws OperacionNoValidaException, AccesoDatosException;
	/** Quita un tipo de habitación del hotel si ninguna reserva lo incluye */
	public Hotel eliminarTipoHabitacion(String nombreHotel, TipoHabitacion tipo)
			throws OperacionNoValidaException, AccesoDatosException;

}
