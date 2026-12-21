package es.unican.ps.uchoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import es.unican.ps.uchoteles.businessLayer.IConsultaHotelesLocal;
import es.unican.ps.uchoteles.businessLayer.IRealizarReservaLocal;
import es.unican.ps.uchoteles.entities.DatosCliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.DisponibilidadHabitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoTarjeta;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import es.unican.ps.uchoteles.exceptions.BloqueoCaducadoException;
import es.unican.ps.uchoteles.exceptions.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/**
 * Backing Bean del caso de uso Reservar (CU-03), que incluye buscar hotel (CU-01
 * y CU-02). Es de sesión porque la reserva ocupa varias páginas y porque
 * ProcesoReserva tiene estado: cada cliente necesita su propia instancia.
 * Lo usan las vistas JSF y llama a la capa de negocio por IConsultaHoteles e
 * IRealizarReserva, nunca a los DAO.
 */
@SuppressWarnings("serial")
@Named
@SessionScoped
public class ReservaBean implements Serializable {

	private static final String HOTELES = "hoteles.xhtml";
	private static final String DISPONIBILIDAD = "disponibilidad.xhtml";
	private static final String DATOS_RESERVA = "datosReserva.xhtml";
	private static final String CONFIRMACION = "confirmacion.xhtml";
	private static final String INICIO = "index.xhtml";
	private static final String REDIRECT = "?faces-redirect=true";

	@EJB
	private IConsultaHotelesLocal consultaHoteles;

	@EJB
	private IRealizarReservaLocal procesoReserva;

	private String nombre;
	private String localidad;
	private List<Hotel> hoteles = new ArrayList<Hotel>();
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private Hotel hotel;
	private List<LineaSeleccion> lineas = new ArrayList<LineaSeleccion>();
	private double importe;
	private DatosCliente cliente = new DatosCliente();
	private DatosPago pago = new DatosPago();
	private Integer mesCaducidad;
	private Integer anhoCaducidad;
	private Integer idReserva;

	/** Constructor vacío que necesita CDI */
	public ReservaBean() {
	}

	/** Busca por nombre y, si no se ha indicado, por localidad. */
	public String doBuscar() {
		hoteles = new ArrayList<Hotel>();
		boolean porNombre = nombre != null && !nombre.isBlank();
		if (!porNombre && (localidad == null || localidad.isBlank())) {
			return error("Introduzca el nombre o la localidad del hotel");
		}
		try {
			if (porNombre) {
				Hotel encontrado = consultaHoteles.hotelPorNombre(nombre.trim());
				if (encontrado == null) {
					return error("Hotel no encontrado");
				}
				hoteles.add(encontrado);
			} else {
				hoteles.addAll(consultaHoteles.hotelesPorLocalidad(localidad.trim()));
				if (hoteles.isEmpty()) {
					return error("No existen hoteles para esa localidad");
				}
			}
		} catch (AccesoDatosException e) {
			return error(e.getMessage());
		}
		return HOTELES + REDIRECT;
	}

	/** Botón de un hotel de la lista: consulta las habitaciones libres en las fechas y va a disponibilidad */
	public String doConsultarDisponibilidad(Hotel elegido) {
		hotel = elegido;
		try {
			cargarDisponibilidad();
		} catch (OperacionNoValidaException | AccesoDatosException e) {
			return error(e.getMessage());
		}
		if (lineas.isEmpty()) {
			return error("No hay disponibilidad, pruebe otras fechas");
		}
		return DISPONIBILIDAD + REDIRECT;
	}

	/** Botón Reservar: manda a negocio las habitaciones elegidas, guarda el importe y va a datosReserva */
	public String doReservar() {
		List<ReservaTipoHabitacion> seleccion = new ArrayList<ReservaTipoHabitacion>();
		for (LineaSeleccion linea : lineas) {
			if (linea.getNumHabitaciones() > 0) {
				seleccion.add(new ReservaTipoHabitacion(linea.getDisponibilidad().getHabitacion(),
						linea.getNumHabitaciones()));
			}
		}
		try {
			importe = procesoReserva.seleccionarHabitaciones(seleccion);
		} catch (HabitacionNoDisponibleException | OperacionNoValidaException | AccesoDatosException e) {
			return error(e.getMessage());
		}
		return DATOS_RESERVA + REDIRECT;
	}

	/** Botón Enviar: comprueba que la tarjeta no está caducada, confirma la reserva y va a la confirmación */
	public String doEnviar() {
		// El año lo valida la vista; dentro del año actual también cuenta el mes
		LocalDate hoy = LocalDate.now();
		if (anhoCaducidad == hoy.getYear() && mesCaducidad < hoy.getMonthValue()) {
			return error("La tarjeta está caducada");
		}
		pago.setMesCaducidad(mesCaducidad);
		pago.setAnhoCaducidad(anhoCaducidad);
		try {
			idReserva = procesoReserva.confirmarReserva(cliente, pago);
		} catch (BloqueoCaducadoException | HabitacionNoDisponibleException e) {
			// La selección ya no vale: hay que volver a elegir habitaciones
			error(e.getMessage());
			return volverASeleccionar();
		} catch (OperacionNoValidaException | AccesoDatosException e) {
			return error(e.getMessage());
		}
		// Los datos personales y de la tarjeta no se quedan en la sesión
		cliente = new DatosCliente();
		pago = new DatosPago();
		mesCaducidad = null;
		anhoCaducidad = null;
		hotel = null;
		importe = 0;
		lineas = new ArrayList<LineaSeleccion>();
		return CONFIRMACION + REDIRECT;
	}

	/** Termina el proceso: la siguiente reserva empieza con una sesión nueva. */
	public String doCerrar() {
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return INICIO + REDIRECT;
	}

	/** Si el bloqueo ha caducado o ya no hay habitaciones, recarga la disponibilidad para elegir otra vez */
	private String volverASeleccionar() {
		importe = 0;
		try {
			cargarDisponibilidad();
		} catch (OperacionNoValidaException | AccesoDatosException e) {
			error(e.getMessage());
		}
		return DISPONIBILIDAD;
	}

	/** Pide la disponibilidad a ProcesoReserva y crea una línea por tipo de habitación */
	private void cargarDisponibilidad() throws OperacionNoValidaException, AccesoDatosException {
		lineas = new ArrayList<LineaSeleccion>();
		for (DisponibilidadHabitacion d : procesoReserva.consultarDisponibilidad(hotel.getNombre(), fechaEntrada,
				fechaSalida)) {
			lineas.add(new LineaSeleccion(d));
		}
	}

	/** Muestra el mensaje en la página actual (null: no se navega). */
	private String error(String mensaje) {
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, mensaje));
		return null;
	}

	/** Tipos de tarjeta para el desplegable de datosReserva */
	public TipoTarjeta[] getTiposTarjeta() {
		return TipoTarjeta.values();
	}

	/** Año actual, para que la vista no deje elegir un año de caducidad pasado */
	public int getAnhoActual() {
		return LocalDate.now().getYear();
	}

	/** Getters y setters que usan las vistas JSF */
	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getLocalidad() {
		return localidad;
	}

	public void setLocalidad(String localidad) {
		this.localidad = localidad;
	}

	public List<Hotel> getHoteles() {
		return hoteles;
	}

	public LocalDate getFechaEntrada() {
		return fechaEntrada;
	}

	public void setFechaEntrada(LocalDate fechaEntrada) {
		this.fechaEntrada = fechaEntrada;
	}

	public LocalDate getFechaSalida() {
		return fechaSalida;
	}

	public void setFechaSalida(LocalDate fechaSalida) {
		this.fechaSalida = fechaSalida;
	}

	public Hotel getHotel() {
		return hotel;
	}

	public List<LineaSeleccion> getLineas() {
		return lineas;
	}

	public double getImporte() {
		return importe;
	}

	public DatosCliente getCliente() {
		return cliente;
	}

	public DatosPago getPago() {
		return pago;
	}

	public Integer getMesCaducidad() {
		return mesCaducidad;
	}

	public void setMesCaducidad(Integer mesCaducidad) {
		this.mesCaducidad = mesCaducidad;
	}

	public Integer getAnhoCaducidad() {
		return anhoCaducidad;
	}

	public void setAnhoCaducidad(Integer anhoCaducidad) {
		this.anhoCaducidad = anhoCaducidad;
	}

	public Integer getIdReserva() {
		return idReserva;
	}
}
