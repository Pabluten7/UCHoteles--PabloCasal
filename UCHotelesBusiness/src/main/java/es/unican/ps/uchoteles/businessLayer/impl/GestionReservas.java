package es.unican.ps.uchoteles.businessLayer.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import es.unican.ps.uchoteles.businessLayer.IConsultaReservasHotelLocal;
import es.unican.ps.uchoteles.businessLayer.IConsultaReservasHotelRemote;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasLocal;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasRemote;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IReservasDAOLocal;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.LimiteCancelacionException;
import es.unican.ps.uchoteles.exceptions.ReservaNoAccesibleException;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/** EJB sin estado de la capa de negocio que implementa IGestionReservas e IConsultaReservasHotel. Usa los DAO de reservas y hoteles */
@Stateless
@PermitAll
public class GestionReservas implements IGestionReservasLocal, IGestionReservasRemote, IConsultaReservasHotelLocal,
		IConsultaReservasHotelRemote {

	/** Días que tienen que faltar para la entrada para poder cancelar (S17) */
	public static final int DIAS_LIMITE_CANCELACION = 2;

	@EJB
	private IReservasDAOLocal reservasDAO;

	@EJB
	private IHotelesDAOLocal hotelesDAO;

	/** Constructor que usa el contenedor. Los DAO se inyectan con @EJB */
	public GestionReservas() {
	}

	/** Constructor para las pruebas unitarias, que pasan los DAO simulados */
	public GestionReservas(IReservasDAOLocal reservasDAO, IHotelesDAOLocal hotelesDAO) {
		this.reservasDAO = reservasDAO;
		this.hotelesDAO = hotelesDAO;
	}

	/** CU-04: busca la reserva en ReservasDAO y comprueba que el DNI es el de su cliente */
	@Override
	public Reserva consultarReserva(Integer idReserva, String dni)
			throws ReservaNoAccesibleException, AccesoDatosException {
		Reserva reserva = reservasDAO.reservaPorId(idReserva);
		if (reserva == null) {
			return null;
		}
		if (dni == null || reserva.getCliente() == null || !dni.equals(reserva.getCliente().getDni())) {
			throw new ReservaNoAccesibleException();
		}
		return reserva;
	}

	/** CU-05: consulta la reserva, comprueba el plazo y la borra con ReservasDAO */
	@Override
	public Reserva cancelarReserva(Integer idReserva, String dni)
			throws ReservaNoAccesibleException, LimiteCancelacionException, AccesoDatosException {
		Reserva reserva = consultarReserva(idReserva, dni);
		if (reserva == null) {
			return null;
		}
		if (LocalDate.now().isAfter(reserva.getFechaEntrada().minusDays(DIAS_LIMITE_CANCELACION))) {
			throw new LimiteCancelacionException();
		}
		return reservasDAO.eliminaReserva(reserva);
	}

	/** CU-07: pide al DAO las reservas del hotel y las ordena por fecha de entrada (S18) */
	@Override
	@RolesAllowed("GERENTE")
	public List<Reserva> reservasHotel(String nombreHotel) throws AccesoDatosException {
		Hotel hotel = hotelesDAO.hotelPorNombre(nombreHotel);
		List<Reserva> reservas = new ArrayList<Reserva>();
		if (hotel == null) {
			return reservas;
		}
		reservas.addAll(reservasDAO.reservasPorHotel(hotel));
		reservas.sort(Comparator.comparing(Reserva::getFechaEntrada));
		return reservas;
	}
}
