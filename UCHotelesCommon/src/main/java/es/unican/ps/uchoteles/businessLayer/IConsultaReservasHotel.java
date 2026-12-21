package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

/** Interfaz de negocio del gerente para ver las reservas de un hotel (CU-07). La implementa GestionReservas */
public interface IConsultaReservasHotel {

	/** Devuelve las reservas del hotel ordenadas por fecha de entrada. Solo la puede usar el rol GERENTE */
	public List<Reserva> reservasHotel(String nombreHotel) throws AccesoDatosException;

}
