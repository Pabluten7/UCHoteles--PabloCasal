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

public interface IRealizarReserva {

	public List<DisponibilidadHabitacion> consultarDisponibilidad(String nombreHotel, LocalDate fechaEntrada,
			LocalDate fechaSalida) throws OperacionNoValidaException, AccesoDatosException;
	public double seleccionarHabitaciones(List<ReservaTipoHabitacion> seleccion)
			throws HabitacionNoDisponibleException, OperacionNoValidaException, AccesoDatosException;
	public Integer confirmarReserva(DatosCliente cliente, DatosPago pago) throws BloqueoCaducadoException,
			HabitacionNoDisponibleException, OperacionNoValidaException, AccesoDatosException;

}
