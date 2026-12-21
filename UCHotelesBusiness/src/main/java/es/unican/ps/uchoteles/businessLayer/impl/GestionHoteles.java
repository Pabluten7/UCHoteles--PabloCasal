package es.unican.ps.uchoteles.businessLayer.impl;

import java.util.List;

import es.unican.ps.uchoteles.businessLayer.IConsultaHotelesLocal;
import es.unican.ps.uchoteles.businessLayer.IConsultaHotelesRemote;
import es.unican.ps.uchoteles.businessLayer.IGestionHotelesLocal;
import es.unican.ps.uchoteles.businessLayer.IGestionHotelesRemote;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IReservasDAOLocal;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/** EJB sin estado de la capa de negocio que implementa IConsultaHoteles e IGestionHoteles. Lo llama la capa web y usa los DAO de hoteles y reservas */
@Stateless
@PermitAll
public class GestionHoteles implements IConsultaHotelesLocal, IConsultaHotelesRemote, IGestionHotelesLocal,
		IGestionHotelesRemote {

	@EJB
	private IHotelesDAOLocal hotelesDAO;

	@EJB
	private IReservasDAOLocal reservasDAO;

	/** Constructor que usa el contenedor. Los DAO se inyectan con @EJB */
	public GestionHoteles() {
	}

	/** Constructor para las pruebas unitarias, que pasan los DAO simulados */
	public GestionHoteles(IHotelesDAOLocal hotelesDAO, IReservasDAOLocal reservasDAO) {
		this.hotelesDAO = hotelesDAO;
		this.reservasDAO = reservasDAO;
	}

	/** CU-01: busca el hotel por su nombre en HotelesDAO */
	@Override
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException {
		return hotelesDAO.hotelPorNombre(nombre);
	}

	/** CU-02: busca los hoteles de la localidad en HotelesDAO */
	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException {
		return hotelesDAO.hotelesPorLocalidad(localidad);
	}

	/** CU-09: añade el tipo al hotel si no lo tenía y los datos son válidos, y guarda el hotel */
	@Override
	@RolesAllowed("GERENTE")
	public Hotel anhadirTipoHabitacion(String nombreHotel, Habitacion habitacion)
			throws OperacionNoValidaException, AccesoDatosException {
		Hotel hotel = buscarHotel(nombreHotel);
		if (habitacion == null || habitacion.getTipo() == null) {
			throw new OperacionNoValidaException("falta el tipo de habitación");
		}
		if (hotel.habitacionDeTipo(habitacion.getTipo()) != null) {
			throw new OperacionNoValidaException("el tipo " + habitacion.getTipo() + " ya existe en el hotel");
		}
		comprobarDatos(habitacion);
		hotel.getHabitaciones().add(new Habitacion(habitacion.getTipo(), habitacion.getPrecioPorNoche(),
				habitacion.getDisponibles()));
		return hotelesDAO.modificaHotel(hotel);
	}

	/** CU-08: cambia precio y disponibles de tipos que ya existen, y guarda el hotel */
	@Override
	@RolesAllowed("GERENTE")
	public Hotel modificarHabitaciones(String nombreHotel, List<Habitacion> habitaciones)
			throws OperacionNoValidaException, AccesoDatosException {
		if (habitaciones == null || habitaciones.isEmpty()) {
			throw new OperacionNoValidaException("no se ha indicado ningún tipo de habitación");
		}
		Hotel hotel = buscarHotel(nombreHotel);
		for (Habitacion h : habitaciones) {
			if (h == null || h.getTipo() == null || hotel.habitacionDeTipo(h.getTipo()) == null) {
				throw new OperacionNoValidaException("el tipo de habitación no existe en el hotel");
			}
			comprobarDatos(h);
		}
		for (Habitacion h : habitaciones) {
			Habitacion delHotel = hotel.habitacionDeTipo(h.getTipo());
			delHotel.setPrecioPorNoche(h.getPrecioPorNoche());
			delHotel.setDisponibles(h.getDisponibles());
		}
		return hotelesDAO.modificaHotel(hotel);
	}

	/** CU-10: quita el tipo si ninguna reserva del hotel lo usa (S14), y guarda el hotel */
	@Override
	@RolesAllowed("GERENTE")
	public Hotel eliminarTipoHabitacion(String nombreHotel, TipoHabitacion tipo)
			throws OperacionNoValidaException, AccesoDatosException {
		Hotel hotel = buscarHotel(nombreHotel);
		Habitacion habitacion = hotel.habitacionDeTipo(tipo);
		if (habitacion == null) {
			throw new OperacionNoValidaException("el tipo de habitación no existe en el hotel");
		}
		for (Reserva r : reservasDAO.reservasPorHotel(hotel)) {
			for (ReservaTipoHabitacion rth : r.getTiposHabitacion()) {
				if (rth.getHabitacion().getTipo() == tipo) {
					throw new OperacionNoValidaException("el tipo " + tipo + " tiene reservas");
				}
			}
		}
		hotel.getHabitaciones().remove(habitacion);
		return hotelesDAO.modificaHotel(hotel);
	}

	/** Busca el hotel en el DAO y lanza OperacionNoValidaException si no existe */
	private Hotel buscarHotel(String nombreHotel) throws OperacionNoValidaException, AccesoDatosException {
		Hotel hotel = hotelesDAO.hotelPorNombre(nombreHotel);
		if (hotel == null) {
			throw new OperacionNoValidaException("hotel no encontrado");
		}
		return hotel;
	}

	/** Comprueba que el precio es mayor que 0 y las disponibles no son negativas (S15) */
	private void comprobarDatos(Habitacion h) throws OperacionNoValidaException {
		if (h.getPrecioPorNoche() <= 0) {
			throw new OperacionNoValidaException("el precio por noche debe ser mayor que 0");
		}
		if (h.getDisponibles() < 0) {
			throw new OperacionNoValidaException("el número de habitaciones disponibles no puede ser negativo");
		}
	}
}
