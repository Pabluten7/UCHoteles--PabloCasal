package es.unican.ps.uchoteles.businessLayer;

import java.time.LocalDate;
import java.util.List;

import es.unican.ps.uchoteles.entities.DatosCliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.DisponibilidadHabitacion;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.BloqueoCaducadoException;
import es.unican.ps.uchoteles.exceptions.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;

/** Interfaz de negocio del proceso de reservar (CU-03). La usa la capa web y la implementa ProcesoReserva, que guarda el estado entre llamadas */
public interface IRealizarReserva {

	/** Paso 1: comprueba las fechas y devuelve cuántas habitaciones libres hay de cada tipo */
	public List<DisponibilidadHabitacion> consultarDisponibilidad(String nombreHotel, LocalDate fechaEntrada,
			LocalDate fechaSalida) throws OperacionNoValidaException, AccesoDatosException;
	/** Paso 2: comprueba que hay habitaciones libres, guarda la selección con la hora y devuelve el importe */
	public double seleccionarHabitaciones(List<ReservaTipoHabitacion> seleccion)
			throws HabitacionNoDisponibleException, OperacionNoValidaException, AccesoDatosException;
	/** Paso 3: si no han pasado 10 minutos y siguen libres, guarda la reserva con los datos del cliente y devuelve su identificador */
	public Integer confirmarReserva(DatosCliente cliente, DatosPago pago) throws BloqueoCaducadoException,
			HabitacionNoDisponibleException, OperacionNoValidaException, AccesoDatosException;

}
