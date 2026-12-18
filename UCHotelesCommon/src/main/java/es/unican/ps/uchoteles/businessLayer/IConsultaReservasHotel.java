package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

public interface IConsultaReservasHotel {

	public List<Reserva> reservasHotel(String nombreHotel) throws AccesoDatosException;

}
