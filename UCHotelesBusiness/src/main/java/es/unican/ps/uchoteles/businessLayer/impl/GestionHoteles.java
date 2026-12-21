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

@Stateless
@PermitAll
public class GestionHoteles implements IConsultaHotelesLocal, IConsultaHotelesRemote, IGestionHotelesLocal,
		IGestionHotelesRemote {

	@EJB
	private IHotelesDAOLocal hotelesDAO;

	@EJB
	private IReservasDAOLocal reservasDAO;

	public GestionHoteles() {
	}

	public GestionHoteles(IHotelesDAOLocal hotelesDAO, IReservasDAOLocal reservasDAO) {
		this.hotelesDAO = hotelesDAO;
		this.reservasDAO = reservasDAO;
	}

	@Override
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException {
		return hotelesDAO.hotelPorNombre(nombre);
	}

	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException {
		return hotelesDAO.hotelesPorLocalidad(localidad);
	}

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

	private Hotel buscarHotel(String nombreHotel) throws OperacionNoValidaException, AccesoDatosException {
		Hotel hotel = hotelesDAO.hotelPorNombre(nombreHotel);
		if (hotel == null) {
			throw new OperacionNoValidaException("hotel no encontrado");
		}
		return hotel;
	}

	private void comprobarDatos(Habitacion h) throws OperacionNoValidaException {
		if (h.getPrecioPorNoche() <= 0) {
			throw new OperacionNoValidaException("el precio por noche debe ser mayor que 0");
		}
		if (h.getDisponibles() < 0) {
			throw new OperacionNoValidaException("el número de habitaciones disponibles no puede ser negativo");
		}
	}
}
