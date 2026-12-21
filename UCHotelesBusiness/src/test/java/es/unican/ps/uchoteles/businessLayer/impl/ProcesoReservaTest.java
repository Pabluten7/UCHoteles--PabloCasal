package es.unican.ps.uchoteles.businessLayer.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import es.unican.ps.uchoteles.daoLayer.IHotelesDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IReservasDAOLocal;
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
import es.unican.ps.uchoteles.exceptions.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;

/** Prueba unitaria de ProcesoReserva.seleccionarHabitaciones (casos UPR.1 del plan). Los DAO son mocks de Mockito con los datos del Anexo */
public class ProcesoReservaTest {

	private static final double DELTA = 0.001;
	private static final LocalDate D = LocalDate.now().plusDays(30);

	@Mock
	private IHotelesDAOLocal hotelesDAOMock;
	@Mock
	private IReservasDAOLocal reservasDAOMock;

	private ProcesoReserva sut;

	private Hotel sardinero;
	private Hotel bahia;
	private DatosCliente cliente;
	private DatosPago pago;

	/** Crea el ProcesoReserva con los DAO simulados, que devuelven los hoteles y las reservas del Anexo */
	@BeforeEach
	public void inicializa() throws Exception {
		MockitoAnnotations.openMocks(this);
		sut = new ProcesoReserva(hotelesDAOMock, reservasDAOMock);

		sardinero = hotel(1, "Hotel Sardinero", "Plaza de Italia 1", Categoria.FOUR_STARS);
		sardinero.getHabitaciones().add(new Habitacion(TipoHabitacion.INDIVIDUAL, 60, 2));
		sardinero.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 90, 5));
		sardinero.getHabitaciones().add(new Habitacion(TipoHabitacion.SUITE, 200, 1));
		bahia = hotel(2, "Hotel Bahía", "Avenida Alfonso XIII 6", Categoria.THREE_STARS);
		bahia.getHabitaciones().add(new Habitacion(TipoHabitacion.DOBLE, 80, 3));

		Reserva r1 = reserva(1, sardinero, D, D.plusDays(3));
		r1.getTiposHabitacion().add(linea(sardinero, TipoHabitacion.DOBLE, 3));
		Reserva r2 = reserva(2, sardinero, D.plusDays(2), D.plusDays(5));
		r2.getTiposHabitacion().add(linea(sardinero, TipoHabitacion.SUITE, 1));
		r2.getTiposHabitacion().add(linea(sardinero, TipoHabitacion.DOBLE, 1));
		Reserva r3 = reserva(3, sardinero, D.plusDays(10), D.plusDays(12));
		r3.getTiposHabitacion().add(linea(sardinero, TipoHabitacion.INDIVIDUAL, 2));
		Reserva r4 = reserva(4, bahia, D, D.plusDays(2));
		r4.getTiposHabitacion().add(linea(bahia, TipoHabitacion.DOBLE, 3));

		when(hotelesDAOMock.hotelPorNombre("Hotel Sardinero")).thenReturn(sardinero);
		when(hotelesDAOMock.hotelPorNombre("Hotel Bahía")).thenReturn(bahia);
		when(reservasDAOMock.reservasPorHotel(sardinero)).thenReturn(List.of(r1, r2, r3));
		when(reservasDAOMock.reservasPorHotel(bahia)).thenReturn(List.of(r4));

		cliente = new DatosCliente("44444444D", "Laura", "Ruiz", "Gómez", "laura@correo.es");
		pago = new DatosPago(TipoTarjeta.VISA, "4111111111111111", "123", 12, 2030);
	}

	/** Consulta previa P1: Hotel Sardinero de D a D+3 */
	private void consultaP1() throws Exception {
		sut.consultarDisponibilidad("Hotel Sardinero", D, D.plusDays(3));
	}

	/** Consulta previa P2: Hotel Bahía de D+2 a D+3 */
	private void consultaP2() throws Exception {
		sut.consultarDisponibilidad("Hotel Bahía", D.plusDays(2), D.plusDays(3));
	}

	/** UPR.1a: 1 DOBLE, que son todas las libres. Importe 270 */
	@Test
	public void testUPR1a_unTipoNIgualALibres() throws Exception {
		consultaP1();
		double importe = sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 1));

		assertEquals(270.0, importe, DELTA);
		compruebaCasoValido(sardinero);

		Reserva guardada = new Reserva();
		guardada.setId(5);
		when(reservasDAOMock.creaReserva(any(Reserva.class))).thenReturn(guardada);
		assertEquals(5, sut.confirmarReserva(cliente, pago));
		ArgumentCaptor<Reserva> captor = ArgumentCaptor.forClass(Reserva.class);
		verify(reservasDAOMock).creaReserva(captor.capture());
		Reserva r = captor.getValue();
		assertEquals(1, r.getTiposHabitacion().size());
		assertEquals(TipoHabitacion.DOBLE, r.getTiposHabitacion().get(0).getHabitacion().getTipo());
		assertEquals(1, r.getTiposHabitacion().get(0).getNumHabitaciones());
		assertEquals(90.0, r.getTiposHabitacion().get(0).getPrecioPorNoche(), DELTA);
	}

	/** UPR.1b: 1 INDIVIDUAL. Importe 180 */
	@Test
	public void testUPR1b_unTipoNIgualA1() throws Exception {
		consultaP1();
		double importe = sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 1));

		assertEquals(180.0, importe, DELTA);
		compruebaCasoValido(sardinero);
	}

	/** UPR.1c: 2 INDIVIDUAL y 1 DOBLE. Importe 630 */
	@Test
	public void testUPR1c_variosTipos() throws Exception {
		consultaP1();
		List<ReservaTipoHabitacion> sel = seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 2);
		sel.addAll(seleccion(sardinero, TipoHabitacion.DOBLE, 1));
		double importe = sut.seleccionarHabitaciones(sel);

		assertEquals(630.0, importe, DELTA);
		compruebaCasoValido(sardinero);
	}

	/** UPR.1d: 3 DOBLE una noche, el día que termina otra reserva. Importe 240 */
	@Test
	public void testUPR1d_unaNocheYReservaQueTerminaElDiaDeEntrada() throws Exception {
		consultaP2();
		double importe = sut.seleccionarHabitaciones(seleccion(bahia, TipoHabitacion.DOBLE, 3));

		assertEquals(240.0, importe, DELTA);
		compruebaCasoValido(bahia);
	}

	/** UPR.1e: una habitación más de las libres */
	@Test
	public void testUPR1e_nIgualALibresMasUno() throws Exception {
		consultaP1();
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 3)));

		assertEquals(TipoHabitacion.INDIVIDUAL, e.getTipo());
		compruebaCasoNoValido();
	}

	/** UPR.1f: más habitaciones de las libres */
	@Test
	public void testUPR1f_nMayorQueLibres() throws Exception {
		consultaP1();
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 2)));

		assertEquals(TipoHabitacion.DOBLE, e.getTipo());
		compruebaCasoNoValido();
	}

	/** UPR.1g: un tipo que tiene 0 libres */
	@Test
	public void testUPR1g_tipoConCeroLibres() throws Exception {
		consultaP1();
		List<ReservaTipoHabitacion> sel = seleccion(sardinero, TipoHabitacion.INDIVIDUAL, 1);
		sel.addAll(seleccion(sardinero, TipoHabitacion.SUITE, 1));
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(sel));

		assertEquals(TipoHabitacion.SUITE, e.getTipo());
		compruebaCasoNoValido();
	}

	/** UPR.1h: un tipo que el hotel no tiene */
	@Test
	public void testUPR1h_tipoQueNoExisteEnElHotel() throws Exception {
		consultaP1();
		List<ReservaTipoHabitacion> sel = new ArrayList<ReservaTipoHabitacion>();
		sel.add(new ReservaTipoHabitacion(new Habitacion(TipoHabitacion.JUNIOR_SUITE, 150, 1), 1));
		HabitacionNoDisponibleException e = assertThrows(HabitacionNoDisponibleException.class,
				() -> sut.seleccionarHabitaciones(sel));

		assertEquals(TipoHabitacion.JUNIOR_SUITE, e.getTipo());
		compruebaCasoNoValido();
	}

	/** UPR.1i: 0 habitaciones */
	@Test
	public void testUPR1i_nIgualA0() throws Exception {
		consultaP1();
		assertThrows(OperacionNoValidaException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 0)));

		compruebaCasoNoValido();
	}

	/** UPR.1j: selección vacía */
	@Test
	public void testUPR1j_seleccionVacia() throws Exception {
		consultaP1();
		assertThrows(OperacionNoValidaException.class,
				() -> sut.seleccionarHabitaciones(new ArrayList<ReservaTipoHabitacion>()));

		compruebaCasoNoValido();
	}

	/** UPR.1k: seleccionar sin haber consultado antes la disponibilidad */
	@Test
	public void testUPR1k_sinConsultaPrevia() throws Exception {
		assertThrows(OperacionNoValidaException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 1)));

		compruebaCasoNoValido();
	}

	/** UPR.1l: el DAO falla y llega AccesoDatosException */
	@Test
	public void testUPR1l_falloDeAccesoADatos() throws Exception {
		consultaP1();
		when(reservasDAOMock.reservasPorHotel(sardinero)).thenThrow(new AccesoDatosException());
		assertThrows(AccesoDatosException.class,
				() -> sut.seleccionarHabitaciones(seleccion(sardinero, TipoHabitacion.DOBLE, 1)));

		compruebaCasoNoValido();
	}

	/** En los casos válidos se consultan las reservas y no se guarda ninguna */
	private void compruebaCasoValido(Hotel hotel) throws Exception {
		verify(reservasDAOMock, times(2)).reservasPorHotel(hotel);
		verify(reservasDAOMock, never()).creaReserva(any(Reserva.class));
	}

	/** En los casos no válidos no queda selección y no se guarda ninguna reserva */
	private void compruebaCasoNoValido() throws Exception {
		assertThrows(OperacionNoValidaException.class, () -> sut.confirmarReserva(cliente, pago));
		verify(reservasDAOMock, never()).creaReserva(any(Reserva.class));
	}

	/** Crea un hotel de Santander con su id */
	private static Hotel hotel(int id, String nombre, String direccion, Categoria categoria) {
		Hotel h = new Hotel(nombre, direccion, "Santander", categoria);
		h.setId(id);
		return h;
	}

	/** Crea una reserva con su id */
	private static Reserva reserva(int id, Hotel hotel, LocalDate entrada, LocalDate salida) {
		Reserva r = new Reserva(hotel, entrada, salida);
		r.setId(id);
		return r;
	}

	/** Línea de reserva con el precio del hotel */
	private static ReservaTipoHabitacion linea(Hotel hotel, TipoHabitacion tipo, int n) {
		Habitacion h = hotel.habitacionDeTipo(tipo);
		return new ReservaTipoHabitacion(h, n, h.getPrecioPorNoche());
	}

	/** Selección de un solo tipo, como la que manda la web */
	private static List<ReservaTipoHabitacion> seleccion(Hotel hotel, TipoHabitacion tipo, int n) {
		List<ReservaTipoHabitacion> sel = new ArrayList<ReservaTipoHabitacion>();
		sel.add(new ReservaTipoHabitacion(hotel.habitacionDeTipo(tipo), n));
		return sel;
	}
}
