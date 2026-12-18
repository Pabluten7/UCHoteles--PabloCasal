package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;

public interface IGestionHoteles {

	public Hotel anhadirTipoHabitacion(String nombreHotel, Habitacion habitacion)
			throws OperacionNoValidaException, AccesoDatosException;
	public Hotel modificarHabitaciones(String nombreHotel, List<Habitacion> habitaciones)
			throws OperacionNoValidaException, AccesoDatosException;
	public Hotel eliminarTipoHabitacion(String nombreHotel, TipoHabitacion tipo)
			throws OperacionNoValidaException, AccesoDatosException;

}
