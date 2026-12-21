package es.unican.ps.uchoteles.businessLayer.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.uchoteles.businessLayer.IRealizarReservaRemote;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAORemote;
import es.unican.ps.uchoteles.daoLayer.IReservasDAORemote;
import es.unican.ps.uchoteles.entities.Categoria;
import es.unican.ps.uchoteles.entities.DatosCliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoTarjeta;
import es.unican.ps.uchoteles.exceptions.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;
import jakarta.ejb.embeddable.EJBContainer;
import javax.naming.NamingException;

/**
 * Prueba de integración de ProcesoReserva.seleccionarHabitaciones con los DAO
 * reales (casos IPR.1a-1k del plan de pruebas, que reutilizan los UPR.1x).
 * <p>
 * Los componentes se despliegan en el contenedor embebido de GlassFish, que toma
 * de la instalación indicada por GLASSFISH_HOME la fuente de datos jdbc/uchoteles
 * (MySQL). Antes de cada caso se borra la base de datos y se carga el Anexo 1 a
 * través de los propios DAO.
 */
public class ProcesoReservaIT {

	private static final double DELTA = 0.001;
	private static final LocalDate D = LocalDate.now().plusDays(30);

	private static EJBContainer ec;
	private static IHotelesDAORemote hotelesDAO;
	private static IReservasDAORemote reservasDAO;

	private IRealizarReservaRemote sut;
	private static Hotel sardinero;
	private static Hotel bahia;
	private DatosCliente cliente;
	private DatosPago pago;

	/** Arranca el contenedor EJB embebido de GlassFish y busca los DAO reales */
	@BeforeAll
	public static void initContainer() throws Exception {
		String glassfishHome = System.getenv("GLASSFISH_HOME");
		assertNotNull(glassfishHome, "Falta la variable de entorno GLASSFISH_HOME");
		Map<String, Object> properties = new HashMap<String, Object>();
		properties.put("org.glassfish.ejb.embedded.glassfish.installation.root", glassfishHome);
		ec = EJBContainer.createEJBContainer(properties);
		hotelesDAO = (IHotelesDAORemote) busca("UCHotelesDAO", "HotelesDAO", IHotelesDAORemote.class);
		reservasDAO = (IReservasDAORemote) busca("UCHotelesDAO", "ReservasDAO", IReservasDAORemote.class);
	}

	/** Deja la base de datos como en el Anexo y cierra el contenedor */
	@AfterAll
	public static void closeContainer() throws Exception {
		if (hotelesDAO != null && reservasDAO != null) {
			// La base de datos queda en el estado inicial de las pruebas de aceptación
			cargarAnexo1();
		}
		if (ec != null) {
			ec.close();
		}
	}

	/** Carga el Anexo y pide un ProcesoReserva nuevo al contenedor */
	@BeforeEach
	public void inicializa() throws Exception {
		cargarAnexo1();
		// ProcesoReserva es @Stateful: cada búsqueda da una instancia nueva
		sut = (IRealizarReservaRemote) busca("UCHotelesBusiness", "ProcesoReserva", IRealizarReservaRemote.class);
		cliente = new DatosCliente("44444444D", "Laura", "Ruiz", "Gómez", "laura@correo.es");
		pago = new DatosPago(TipoTarjeta.VISA, "4111111111111111", "123", 12, 2030);
	}

	/** IPR.1a: como UPR.1a, y además comprueba que al confirmar se guarda la reserva */
	@Test
	public void testIPR1a_unTipoNIgualALibres() throws Exception {
		consultaP1();
		double importe = sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 1));
		assertEquals(270.0, importe, DELTA);

		// La reserva solo se guarda al confirmar, y se guarda con la selección
		assertEquals(4, reservasDAO.reservas().size());
		Integer id = sut.confirmarReserva(cliente, pago);
		Reserva guardada = reservasDAO.reservaPorId(id);
		assertNotNull(guardada);
		assertEquals(5, reservasDAO.reservas().size());
		assertEquals("Hotel Sardinero", guardada.getHotel().getNombre());
		assertEquals(D, guardada.getFechaEntrada());
		assertEquals(D.plusDays(3), guardada.getFechaSalida());
		assertEquals(1, guardada.getTiposHabitacion().size());
		assertEquals(TipoHabitacion.DOBLE, guardada.getTiposHabitacion().get(0).getHabitacion().getTipo());
		assertEquals(1, guardada.getTiposHabitacion().get(0).getNumHabitaciones());
		assertEquals(90.0, guardada.getTiposHabitacion().get(0).getPrecioPorNoche(), DELTA);
		assertEquals("44444444D", guardada.getCliente().getDni());
		assertEquals(270.0, guardada.getImporte(), DELTA);
	}

	/** IPR.1b: como UPR.1b, con los DAO y MySQL reales */
	@Test
	public void testIPR1b_unTipoNIgualA1() throws Exception {
		consultaP1();
		assertEquals(180.0, sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 1)), DELTA);
		assertEquals(4, reservasDAO.reservas().size());
	}

	/** IPR.1c: como UPR.1c */
	@Test
	public void testIPR1c_variosTipos() throws Exception {
		consultaP1();
		List<ReservaTipoHabitacion> sel = seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 2);
		sel.addAll(seleccion(sardinero, TipoHabitacion.DOBLE, 1));
		assertEquals(630.0, sut.seleccionarHabitaciones(sel), DELTA);
	}

	/** IPR.1d: como UPR.1d */
	@Test
	public void testIPR1d_unaNocheYReservaQueTerminaElDiaDeEntrada() throws Exception {
		consultaP2();
		assertEquals(240.0, sut.seleccionarHabitaciones(seleccion(bahia, TipoHabitacion.DOBLE, 3)), DELTA);
	}

	/** IPR.1e: como UPR.1e */
	@Test
	public void testIPR1e_nIgualALibresMasUno() throws Exception {
		consultaP1();
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 3)));
		assertEquals(TipoHabitacion.INDIVIDUAL, e.getTipo());
		compruebaCasoNoValido();
	}

	/** IPR.1f: como UPR.1f */
	@Test
	public void testIPR1f_nMayorQueLibres() throws Exception {
		consultaP1();
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 2)));
		assertEquals(TipoHabitacion.DOBLE, e.getTipo());
		compruebaCasoNoValido();
	}

	/** IPR.1g: como UPR.1g */
	@Test
	public void testIPR1g_tipoConCeroLibres() throws Exception {
		consultaP1();
		List<ReservaTipoHabitacion> sel = seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 1);
		sel.addAll(seleccion(sardinero, TipoHabitacion.SUITE, 1));
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(sel));
		assertEquals(TipoHabitacion.SUITE, e.getTipo());
		compruebaCasoNoValido();
	}

	/** IPR.1h: como UPR.1h */
	@Test
	public void testIPR1h_tipoQueNoExisteEnElHotel() throws Exception {
		consultaP1();
		List<ReservaTipoHabitacion> sel = new ArrayList<ReservaTipoHabitacion>();
		sel.add(new ReservaTipoHabitacion(new Habitacion(TipoHabitacion.JUNIOR_SUITE, 150, 1), 1));
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(sel));
		assertEquals(TipoHabitacion.JUNIOR_SUITE, e.getTipo());
		compruebaCasoNoValido();
	}

	/** IPR.1i: como UPR.1i */
	@Test
	public void testIPR1i_nIgualA0() throws Exception {
		consultaP1();
		assertThrows(OperacionNoValidaException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 0)));
		compruebaCasoNoValido();
	}

	/** IPR.1j: como UPR.1j */
	@Test
	public void testIPR1j_seleccionVacia() throws Exception {
		consultaP1();
		assertThrows(OperacionNoValidaException.class,
				() -> sut.seleccionarHabitaciones(new ArrayList<ReservaTipoHabitacion>()));
		compruebaCasoNoValido();
	}

	/** IPR.1k: como UPR.1k */
	@Test
	public void testIPR1k_sinConsultaPrevia() throws Exception {
		assertThrows(OperacionNoValidaException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 1)));
		compruebaCasoNoValido();
	}

	// ---------------------------------------------------------------------

	/**
	 * Busca un bean por JNDI. El contenedor embebido mete todos los módulos en la
	 * aplicación "ejb-app" y nombra cada módulo por su fichero: UCHotelesDAO si se
	 * lanza desde el proyecto raíz (target/UCHotelesDAO.jar) o UCHotelesDAO-0_0_1
	 * si se lanza solo este módulo (jar del repositorio local de Maven).
	 */
	private static Object busca(String modulo, String bean, Class<?> interfaz) throws NamingException {
		NamingException ultima = null;
		for (String m : new String[] { modulo, modulo + "-0_0_1" }) {
			for (String app : new String[] { "", "ejb-app/" }) {
				try {
					return ec.getContext().lookup("java:global/" + app + m + "/" + bean + "!" + interfaz.getName());
				} catch (NamingException e) {
					ultima = e;
				}
			}
		}
		throw ultima;
	}

	/** Consulta previa P1: Hotel Sardinero de D a D+3 */
	private void consultaP1() throws Exception {
		sut.consultarDisponibilidad("Hotel Sardinero", D, D.plusDays(3));
	}

	/** Consulta previa P2: Hotel Bahía de D+2 a D+3 */
	private void consultaP2() throws Exception {
		sut.consultarDisponibilidad("Hotel Bahía", D.plusDays(2), D.plusDays(3));
	}

	/** En los casos no válidos no queda selección ni se guarda ninguna reserva. */
	private void compruebaCasoNoValido() throws Exception {
		assertThrows(OperacionNoValidaException.class, () -> sut.confirmarReserva(cliente, pago));
		assertEquals(4, reservasDAO.reservas().size());
	}

	/** Selección de un solo tipo, como la que manda la web */
	private static List<ReservaTipoHabitacion> seleccion(Hotel hotel, TipoHabitacion tipo, int n) {
		List<ReservaTipoHabitacion> sel = new ArrayList<ReservaTipoHabitacion>();
		sel.add(new ReservaTipoHabitacion(hotel.habitacionDeTipo(tipo), n));
		return sel;
	}

	/** Anexo 1 del plan de pruebas (D = hoy + 30 días), cargado con los DAO. */
	private static void cargarAnexo1() throws Exception {
		for (Reserva r : reservasDAO.reservas()) {
			reservasDAO.eliminaReserva(r);
		}
		for (Hotel h : hotelesDAO.hoteles()) {
			hotelesDAO.eliminaHotel(h);
		}

		Hotel h = new Hotel("Hotel Sardinero", "Plaza de Italia 1", "Santander", Categoria.FOUR_STARS);
		h.getHabitaciones().add(new Habitacion(TipoHabitacion.INDIVIDUAL, 60, 2));
		h.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 90, 5));
		h.getHabitaciones().add(new Habitacion(TipoHabitacion.SUITE, 200, 1));
		sardinero = hotelesDAO.creaHotel(h);

		h = new Hotel("Hotel Bahía", "Avenida Alfonso XIII 6", "Santander", Categoria.THREE_STARS);
		h.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 80, 3));
		bahia = hotelesDAO.creaHotel(h);

		h = new Hotel("Hotel Picos", "Calle del Sol 3", "Potes", Categoria.TWO_STARS);
		h.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 70, 2));
		hotelesDAO.creaHotel(h);

		creaReserva(sardinero, D, D.plusDays(3), cliente("11111111A", "Ana", "García", "López"),
				TipoTarjeta.VISA, linea(sardinero, TipoHabitacion.DOBLE, 3));
		creaReserva(sardinero, D.plusDays(2), D.plusDays(5), cliente("22222222B", "Juan", "Pérez", "Martín"),
				TipoTarjeta.MASTERCARD, linea(sardinero, TipoHabitacion.SUITE, 1),
				linea(sardinero, TipoHabitacion.DOBLE, 1));
		creaReserva(sardinero, D.plusDays(10), D.plusDays(12), cliente("33333333C", "Eva", "López", "Ruiz"),
				TipoTarjeta.AMERICAN_EXPRESS, linea(sardinero, TipoHabitacion.INDIVIDUAL, 2));
		creaReserva(bahia, D, D.plusDays(2), cliente("11111111A", "Ana", "García", "López"), TipoTarjeta.VISA,
				linea(bahia, TipoHabitacion.DOBLE, 3));
	}

	/** Guarda una reserva del Anexo con ReservasDAO */
	private static void creaReserva(Hotel hotel, LocalDate entrada, LocalDate salida, DatosCliente cliente,
			TipoTarjeta tarjeta, ReservaTipoHabitacion... lineas) throws Exception {
		Reserva r = new Reserva(hotel, entrada, salida);
		r.setCliente(cliente);
		r.setDatosPago(new DatosPago(tarjeta, "4111111111111111", "123", 12, 2030));
		for (ReservaTipoHabitacion l : lineas) {
			r.getTiposHabitacion().add(l);
		}
		reservasDAO.creaReserva(r);
	}

	/** Datos de un cliente de prueba */
	private static DatosCliente cliente(String dni, String nombre, String apellido1, String apellido2) {
		return new DatosCliente(dni, nombre, apellido1, apellido2, nombre.toLowerCase() + "@correo.es");
	}

	/** Línea de reserva con el precio del hotel */
	private static ReservaTipoHabitacion linea(Hotel hotel, TipoHabitacion tipo, int n) {
		Habitacion h = hotel.habitacionDeTipo(tipo);
		return new ReservaTipoHabitacion(h, n, h.getPrecioPorNoche());
	}
}
