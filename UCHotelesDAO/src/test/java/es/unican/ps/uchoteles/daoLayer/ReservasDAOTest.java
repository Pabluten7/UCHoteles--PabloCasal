package es.unican.ps.uchoteles.daoLayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.uchoteles.entities.Categoria;
import es.unican.ps.uchoteles.entities.DatosCliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoTarjeta;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

/**
 * Prueba unitaria de ReservasDAO.reservasPorHotel (casos URD.1a-1e del plan de
 * pruebas). El DAO se prueba solo, sin servidor ni capa de negocio, contra la
 * base de datos de pruebas uchoteles_test cargada con el Anexo 1 del plan.
 * Antes de cada caso se regeneran las tablas y se vuelve a cargar el Anexo 1.
 */
public class ReservasDAOTest {

	private static final LocalDate D = LocalDate.now().plusDays(30);

	private EntityManagerFactory emf;
	private EntityManager em;
	private ReservasDAO sut;

	private Hotel sardinero;
	private Hotel bahia;
	private Hotel picos;

	/** Crea el EntityManager de la unidad de pruebas, carga el Anexo y crea el DAO con él */
	@BeforeEach
	public void setUp() {
		emf = Persistence.createEntityManagerFactory("UCHotelesTestPU");
		em = emf.createEntityManager();
		cargarAnexo1();
		em.clear();
		sut = new ReservasDAO(em);
	}

	/** Cierra el EntityManager y la factoría */
	@AfterEach
	public void tearDown() {
		if (em != null && em.isOpen()) {
			em.close();
		}
		if (emf != null && emf.isOpen()) {
			emf.close();
		}
	}

	/** URD.1a: hotel con varias reservas. Salen las 1, 2 y 3 con sus líneas */
	@Test
	public void testURD1a_hotelConVariasReservas() throws AccesoDatosException {
		assertEquals(1, sardinero.getId());

		List<Reserva> reservas = sut.reservasPorHotel(sardinero);

		assertEquals(List.of(1, 2, 3), ids(reservas));
		for (Reserva r : reservas) {
			assertEquals(sardinero.getId(), r.getHotel().getId());
		}
		// Cada reserva lleva sus ReservaTipoHabitacion (habitación, número y precio)
		compruebaLinea(reservas.get(0), 0, TipoHabitacion.DOBLE, 3, 90.0);
		assertEquals(2, reservas.get(1).getTiposHabitacion().size());
		compruebaLinea(reservas.get(1), 0, TipoHabitacion.SUITE, 1, 200.0);
		compruebaLinea(reservas.get(1), 1, TipoHabitacion.DOBLE, 1, 90.0);
		compruebaLinea(reservas.get(2), 0, TipoHabitacion.INDIVIDUAL, 2, 60.0);
		// Sea cual sea su fecha: la reserva 3 no se solapa con las otras y también sale
		assertEquals(D.plusDays(10), reservas.get(2).getFechaEntrada());
	}

	/** URD.1b: hotel con una reserva */
	@Test
	public void testURD1b_hotelConUnaReserva() throws AccesoDatosException {
		assertEquals(2, bahia.getId());

		List<Reserva> reservas = sut.reservasPorHotel(bahia);

		assertEquals(List.of(4), ids(reservas));
		compruebaLinea(reservas.get(0), 0, TipoHabitacion.DOBLE, 3, 80.0);
	}

	/** URD.1c: hotel sin reservas, lista vacía */
	@Test
	public void testURD1c_hotelSinReservas() throws AccesoDatosException {
		assertEquals(3, picos.getId());

		List<Reserva> reservas = sut.reservasPorHotel(picos);

		assertTrue(reservas.isEmpty());
	}

	/** URD.1d: hotel que no está guardado, lista vacía */
	@Test
	public void testURD1d_hotelNoGuardado() throws AccesoDatosException {
		Hotel noGuardado = new Hotel("Hotel Inexistente", "Calle Falsa 1", "Santander", Categoria.ONE_STAR);
		noGuardado.setId(99);

		List<Reserva> reservas = sut.reservasPorHotel(noGuardado);

		assertTrue(reservas.isEmpty());
	}

	/** URD.1e: si la base de datos no responde llega AccesoDatosException */
	@Test
	public void testURD1e_baseDeDatosNoAccesible() {
		// BD no accesible: el EntityManager falla en cualquier consulta, como
		// cuando no hay conexión con MySQL.
		EntityManager emSinConexion = mock(EntityManager.class);
		when(emSinConexion.createNamedQuery(anyString(), any()))
				.thenThrow(new PersistenceException("No se puede conectar con la base de datos"));
		ReservasDAO daoSinConexion = new ReservasDAO(emSinConexion);

		assertThrows(AccesoDatosException.class, () -> daoSinConexion.reservasPorHotel(sardinero));
	}

	// ---------------------------------------------------------------------
	// Anexo 1 del plan de pruebas (D = hoy + 30 días)
	// ---------------------------------------------------------------------

	/** Guarda los hoteles y las reservas del Anexo */
	private void cargarAnexo1() {
		em.getTransaction().begin();

		sardinero = new Hotel("Hotel Sardinero", "Plaza de Italia 1", "Santander", Categoria.FOUR_STARS);
		sardinero.getHabitaciones().add(new Habitacion(TipoHabitacion.INDIVIDUAL, 60, 2));
		sardinero.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 90, 5));
		sardinero.getHabitaciones().add(new Habitacion(TipoHabitacion.SUITE, 200, 1));
		em.persist(sardinero);
		em.flush();

		bahia = new Hotel("Hotel Bahía", "Avenida Alfonso XIII 6", "Santander", Categoria.THREE_STARS);
		bahia.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 80, 3));
		em.persist(bahia);
		em.flush();

		picos = new Hotel("Hotel Picos", "Calle del Sol 3", "Potes", Categoria.TWO_STARS);
		picos.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 70, 2));
		em.persist(picos);
		em.flush();

		DatosCliente ana = new DatosCliente("11111111A", "Ana", "García", "López", "ana@correo.es");
		DatosCliente juan = new DatosCliente("22222222B", "Juan", "Pérez", "Martín", "juan@correo.es");
		DatosCliente eva = new DatosCliente("33333333C", "Eva", "López", "Ruiz", "eva@correo.es");

		persisteReserva(sardinero, D, D.plusDays(3), copia(ana), pago(TipoTarjeta.VISA),
				linea(sardinero, TipoHabitacion.DOBLE, 3));
		persisteReserva(sardinero, D.plusDays(2), D.plusDays(5), juan, pago(TipoTarjeta.MASTERCARD),
				linea(sardinero, TipoHabitacion.SUITE, 1), linea(sardinero, TipoHabitacion.DOBLE, 1));
		persisteReserva(sardinero, D.plusDays(10), D.plusDays(12), eva, pago(TipoTarjeta.AMERICAN_EXPRESS),
				linea(sardinero, TipoHabitacion.INDIVIDUAL, 2));
		persisteReserva(bahia, D, D.plusDays(2), copia(ana), pago(TipoTarjeta.VISA),
				linea(bahia, TipoHabitacion.DOBLE, 3));

		em.getTransaction().commit();
	}

	/** Guarda una reserva con sus líneas, cliente y pago */
	private void persisteReserva(Hotel hotel, LocalDate entrada, LocalDate salida, DatosCliente cliente,
			DatosPago pago, ReservaTipoHabitacion... lineas) {
		Reserva r = new Reserva(hotel, entrada, salida);
		r.setCliente(cliente);
		r.setDatosPago(pago);
		for (ReservaTipoHabitacion l : lineas) {
			r.getTiposHabitacion().add(l);
		}
		em.persist(r);
		em.flush();
	}

	/** Línea de reserva con el precio del hotel */
	private static ReservaTipoHabitacion linea(Hotel hotel, TipoHabitacion tipo, int n) {
		Habitacion h = hotel.habitacionDeTipo(tipo);
		return new ReservaTipoHabitacion(h, n, h.getPrecioPorNoche());
	}

	/** Copia de los datos de un cliente, porque cada reserva tiene los suyos */
	private static DatosCliente copia(DatosCliente c) {
		return new DatosCliente(c.getDni(), c.getNombre(), c.getPrimerApellido(), c.getSegundoApellido(),
				c.getEmail());
	}

	/** Datos de pago de prueba con el tipo de tarjeta indicado */
	private static DatosPago pago(TipoTarjeta tipo) {
		return new DatosPago(tipo, "4111111111111111", "123", 12, 2030);
	}

	/** Ids de una lista de reservas */
	private static List<Integer> ids(List<Reserva> reservas) {
		List<Integer> ids = new ArrayList<Integer>();
		for (Reserva r : reservas) {
			ids.add(r.getId());
		}
		return ids;
	}

	/** Comprueba el tipo, el número y el precio de una línea de la reserva */
	private static void compruebaLinea(Reserva r, int i, TipoHabitacion tipo, int n, double precio) {
		ReservaTipoHabitacion l = r.getTiposHabitacion().get(i);
		assertEquals(tipo, l.getHabitacion().getTipo());
		assertEquals(n, l.getNumHabitaciones());
		assertEquals(precio, l.getPrecioPorNoche(), 0.001);
	}
}
