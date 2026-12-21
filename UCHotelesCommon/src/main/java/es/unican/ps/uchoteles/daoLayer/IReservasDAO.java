package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

/** Interfaz de la capa DAO para las reservas (con sus líneas, cliente y pago). La usa la capa de negocio y la implementa ReservasDAO */
public interface IReservasDAO {

	/** Guarda una reserva nueva y la devuelve con su id */
	public Reserva creaReserva(Reserva reserva) throws AccesoDatosException;
	/** Guarda los cambios de una reserva */
	public Reserva modificaReserva(Reserva reserva) throws AccesoDatosException;
	/** Borra una reserva y devuelve la reserva borrada */
	public Reserva eliminaReserva(Reserva reserva) throws AccesoDatosException;
	/** Busca una reserva por su id, o null si no existe */
	public Reserva reservaPorId(Integer id) throws AccesoDatosException;
	/** Devuelve las reservas de un hotel */
	public List<Reserva> reservasPorHotel(Hotel hotel) throws AccesoDatosException;
	/** Devuelve todas las reservas */
	public List<Reserva> reservas() throws AccesoDatosException;

}
