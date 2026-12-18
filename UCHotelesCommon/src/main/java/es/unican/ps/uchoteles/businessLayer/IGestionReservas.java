package es.unican.ps.uchoteles.businessLayer;

import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.LimiteCancelacionException;
import es.unican.ps.uchoteles.exceptions.ReservaNoAccesibleException;

public interface IGestionReservas {

	public Reserva consultarReserva(Integer idReserva, String dni)
			throws ReservaNoAccesibleException, AccesoDatosException;
	public Reserva cancelarReserva(Integer idReserva, String dni)
			throws ReservaNoAccesibleException, LimiteCancelacionException, AccesoDatosException;

}
