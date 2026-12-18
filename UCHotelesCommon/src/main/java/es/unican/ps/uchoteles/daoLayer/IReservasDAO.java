package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

public interface IReservasDAO {

	public Reserva creaReserva(Reserva reserva) throws AccesoDatosException;
	public Reserva modificaReserva(Reserva reserva) throws AccesoDatosException;
	public Reserva eliminaReserva(Reserva reserva) throws AccesoDatosException;
	public Reserva reservaPorId(Integer id) throws AccesoDatosException;
	public List<Reserva> reservasPorHotel(Hotel hotel) throws AccesoDatosException;
	public List<Reserva> reservas() throws AccesoDatosException;

}
