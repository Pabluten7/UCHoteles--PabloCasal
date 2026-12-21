package es.unican.ps.uchoteles.businessLayer;

import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.LimiteCancelacionException;
import es.unican.ps.uchoteles.exceptions.ReservaNoAccesibleException;

/** Interfaz de negocio del usuario para consultar y cancelar su reserva (CU-04 y CU-05). La implementa GestionReservas */
public interface IGestionReservas {

	/** Devuelve la reserva si el DNI es el de su cliente, o null si no existe */
	public Reserva consultarReserva(Integer idReserva, String dni)
			throws ReservaNoAccesibleException, AccesoDatosException;
	/** Borra la reserva si el DNI es el de su cliente y faltan al menos 2 días para la entrada */
	public Reserva cancelarReserva(Integer idReserva, String dni)
			throws ReservaNoAccesibleException, LimiteCancelacionException, AccesoDatosException;

}
