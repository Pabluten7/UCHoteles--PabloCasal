package es.unican.ps.uchoteles.businessLayer.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import es.unican.ps.uchoteles.businessLayer.IRealizarReservaLocal;
import es.unican.ps.uchoteles.businessLayer.IRealizarReservaRemote;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IReservasDAOLocal;
import es.unican.ps.uchoteles.entities.DatosCliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.DisponibilidadHabitacion;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.BloqueoCaducadoException;
import es.unican.ps.uchoteles.exceptions.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;
import jakarta.annotation.security.PermitAll;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateful;

/** EJB con estado de la capa de negocio que implementa IRealizarReserva. Cada cliente tiene el suyo y guarda el hotel, las fechas y la selección entre los pasos (S2) */
@Stateful
@PermitAll
public class ProcesoReserva implements IRealizarReservaLocal, IRealizarReservaRemote {

	/** Tiempo máximo entre seleccionar las habitaciones y confirmar la reserva (S2) */
	public static final Duration TIEMPO_BLOQUEO = Duration.ofMinutes(10);

	@EJB
	private IHotelesDAOLocal hotelesDAO;

	@EJB
	private IReservasDAOLocal reservasDAO;

	private Hotel hotel;
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private List<ReservaTipoHabitacion> seleccion;
	private LocalDateTime instanteSeleccion;

	/** Constructor que usa el contenedor. Los DAO se inyectan con @EJB */
	public ProcesoReserva() {
	}

	/** Constructor para las pruebas unitarias, que pasan los DAO simulados */
	public ProcesoReserva(IHotelesDAOLocal hotelesDAO, IReservasDAOLocal reservasDAO) {
		this.hotelesDAO = hotelesDAO;
		this.reservasDAO = reservasDAO;
	}

	/** Paso 1 de CU-03: valida las fechas (S6), busca el hotel en el DAO, guarda hotel y fechas y devuelve los tipos con habitaciones libres */
	@Override
	public List<DisponibilidadHabitacion> consultarDisponibilidad(String nombreHotel, LocalDate fechaEntrada,
			LocalDate fechaSalida) throws OperacionNoValidaException, AccesoDatosException {
		if (fechaEntrada == null || fechaSalida == null || fechaEntrada.isBefore(LocalDate.now())
				|| !fechaSalida.isAfter(fechaEntrada)) {
			throw new OperacionNoValidaException("fechas no válidas");
		}
		Hotel h = hotelesDAO.hotelPorNombre(nombreHotel);
		if (h == null) {
			throw new OperacionNoValidaException("hotel no encontrado");
		}
		Map<TipoHabitacion, Integer> libres = calcularLibres(h, fechaEntrada, fechaSalida);

		this.hotel = h;
		this.fechaEntrada = fechaEntrada;
		this.fechaSalida = fechaSalida;
		this.seleccion = null;
		this.instanteSeleccion = null;

		List<DisponibilidadHabitacion> disponibilidad = new ArrayList<DisponibilidadHabitacion>();
		for (Habitacion habitacion : h.getHabitaciones()) {
			int n = libres.get(habitacion.getTipo());
			if (n > 0) {
				disponibilidad.add(new DisponibilidadHabitacion(habitacion, n));
			}
		}
		return disponibilidad;
	}

	/** Paso 2 de CU-03: valida la selección, comprueba la disponibilidad otra vez, guarda la selección con la hora y calcula el importe (S3) */
	@Override
	public double seleccionarHabitaciones(List<ReservaTipoHabitacion> seleccion)
			throws HabitacionNoDisponibleException, OperacionNoValidaException, AccesoDatosException {
		if (hotel == null) {
			throw new OperacionNoValidaException("no se ha consultado la disponibilidad");
		}
		this.seleccion = null;
		this.instanteSeleccion = null;

		Map<TipoHabitacion, Integer> pedidas = habitacionesPedidas(seleccion);
		comprobarDisponibilidad(pedidas);

		List<ReservaTipoHabitacion> nuevaSeleccion = new ArrayList<ReservaTipoHabitacion>();
		double importe = 0;
		int noches = (int) ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
		for (Map.Entry<TipoHabitacion, Integer> pedida : pedidas.entrySet()) {
			Habitacion habitacion = hotel.habitacionDeTipo(pedida.getKey());
			nuevaSeleccion.add(new ReservaTipoHabitacion(habitacion, pedida.getValue(), habitacion.getPrecioPorNoche()));
			importe += pedida.getValue() * habitacion.getPrecioPorNoche() * noches;
		}

		this.seleccion = nuevaSeleccion;
		this.instanteSeleccion = LocalDateTime.now();
		return importe;
	}

	/** Paso 3 de CU-03: comprueba el bloqueo de 10 minutos y la disponibilidad, guarda la reserva con ReservasDAO y limpia el estado */
	@Override
	public Integer confirmarReserva(DatosCliente cliente, DatosPago pago) throws BloqueoCaducadoException,
			HabitacionNoDisponibleException, OperacionNoValidaException, AccesoDatosException {
		if (seleccion == null) {
			throw new OperacionNoValidaException("no se han seleccionado habitaciones");
		}
		if (cliente == null || pago == null) {
			throw new OperacionNoValidaException("faltan los datos del cliente o del pago");
		}
		if (Duration.between(instanteSeleccion, LocalDateTime.now()).compareTo(TIEMPO_BLOQUEO) > 0) {
			seleccion = null;
			instanteSeleccion = null;
			throw new BloqueoCaducadoException();
		}

		Map<TipoHabitacion, Integer> pedidas = new LinkedHashMap<TipoHabitacion, Integer>();
		for (ReservaTipoHabitacion rth : seleccion) {
			pedidas.put(rth.getHabitacion().getTipo(), rth.getNumHabitaciones());
		}
		try {
			comprobarDisponibilidad(pedidas);
		} catch (HabitacionNoDisponibleException e) {
			seleccion = null;
			instanteSeleccion = null;
			throw e;
		}

		Reserva reserva = new Reserva(hotel, fechaEntrada, fechaSalida);
		reserva.setTiposHabitacion(seleccion);
		reserva.setCliente(cliente);
		reserva.setDatosPago(pago);
		Reserva guardada = reservasDAO.creaReserva(reserva);

		hotel = null;
		fechaEntrada = null;
		fechaSalida = null;
		seleccion = null;
		instanteSeleccion = null;
		return guardada.getId();
	}

	/** Valida las líneas de la selección y suma las habitaciones pedidas de cada tipo */
	private Map<TipoHabitacion, Integer> habitacionesPedidas(List<ReservaTipoHabitacion> seleccion)
			throws OperacionNoValidaException {
		if (seleccion == null || seleccion.isEmpty()) {
			throw new OperacionNoValidaException("no se ha seleccionado ninguna habitación");
		}
		Map<TipoHabitacion, Integer> pedidas = new LinkedHashMap<TipoHabitacion, Integer>();
		for (ReservaTipoHabitacion rth : seleccion) {
			if (rth == null || rth.getHabitacion() == null || rth.getHabitacion().getTipo() == null) {
				throw new OperacionNoValidaException("falta el tipo de habitación");
			}
			if (rth.getNumHabitaciones() <= 0) {
				throw new OperacionNoValidaException("el número de habitaciones debe ser mayor que 0");
			}
			pedidas.merge(rth.getHabitacion().getTipo(), rth.getNumHabitaciones(), Integer::sum);
		}
		return pedidas;
	}

	/** Lanza HabitacionNoDisponibleException si de algún tipo se piden más de las que quedan libres */
	private void comprobarDisponibilidad(Map<TipoHabitacion, Integer> pedidas)
			throws HabitacionNoDisponibleException, AccesoDatosException {
		Map<TipoHabitacion, Integer> libres = calcularLibres(hotel, fechaEntrada, fechaSalida);
		for (Map.Entry<TipoHabitacion, Integer> pedida : pedidas.entrySet()) {
			Integer n = libres.get(pedida.getKey());
			if (n == null || pedida.getValue() > n) {
				throw new HabitacionNoDisponibleException(pedida.getKey());
			}
		}
	}

	/** Libres de cada tipo = disponibles menos las de las reservas que se solapan con las fechas (S1). Pide las reservas a ReservasDAO */
	private Map<TipoHabitacion, Integer> calcularLibres(Hotel h, LocalDate entrada, LocalDate salida)
			throws AccesoDatosException {
		Map<TipoHabitacion, Integer> libres = new EnumMap<TipoHabitacion, Integer>(TipoHabitacion.class);
		for (Habitacion habitacion : h.getHabitaciones()) {
			libres.put(habitacion.getTipo(), habitacion.getDisponibles());
		}
		for (Reserva r : reservasDAO.reservasPorHotel(h)) {
			if (r.getFechaEntrada().isBefore(salida) && entrada.isBefore(r.getFechaSalida())) {
				for (ReservaTipoHabitacion rth : r.getTiposHabitacion()) {
					TipoHabitacion tipo = rth.getHabitacion().getTipo();
					if (libres.containsKey(tipo)) {
						libres.put(tipo, libres.get(tipo) - rth.getNumHabitaciones());
					}
				}
			}
		}
		return libres;
	}
}
