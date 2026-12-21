package es.unican.ps.uchoteles.businessLayer.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.naming.NamingException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.sun.enterprise.security.auth.realm.Realm;
import com.sun.enterprise.security.ee.authentication.ProgrammaticLogin;

import es.unican.ps.uchoteles.businessLayer.IConsultaHotelesRemote;
import es.unican.ps.uchoteles.businessLayer.IConsultaReservasHotelRemote;
import es.unican.ps.uchoteles.businessLayer.IGestionHotelesRemote;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasRemote;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.exceptions.OperacionNoValidaException;
import jakarta.ejb.EJBAccessException;
import jakarta.ejb.embeddable.EJBContainer;

/**
 * Comprueba el control de accesos de la capa de negocio (práctica 3.5) en el
 * contenedor embebido, con los usuarios gerente1 (grupo GERENTE) y cliente1
 * (grupo USUARIO).
 * <p>
 * Las operaciones se llaman con un hotel que no existe: así no cambian los datos.
 */
public class SeguridadIT {

	private static final String HOTEL = "Hotel que no existe";

	private static EJBContainer ec;
	private static IConsultaHotelesRemote consultaHoteles;
	private static IGestionHotelesRemote gestionHoteles;
	private static IGestionReservasRemote gestionReservas;
	private static IConsultaReservasHotelRemote consultaReservas;

	private final ProgrammaticLogin login = new ProgrammaticLogin();

	/** Arranca el contenedor embebido con el realm file y los usuarios de prueba, y busca los EJB de negocio */
	@BeforeAll
	public static void initContainer() throws Exception {
		String glassfishHome = System.getenv("GLASSFISH_HOME");
		assertNotNull(glassfishHome, "Falta la variable de entorno GLASSFISH_HOME");
		Map<String, Object> properties = new HashMap<String, Object>();
		properties.put("org.glassfish.ejb.embedded.glassfish.installation.root", glassfishHome);
		ec = EJBContainer.createEJBContainer(properties);
		// El contenedor embebido no copia login.conf: se usa el del dominio
		System.setProperty("java.security.auth.login.config", glassfishHome + "/domains/domain1/config/login.conf");
		// Tampoco copia los usuarios: se dan de alta en el realm file del propio contenedor
		Realm realm = Realm.getInstance("file");
		realm.addUser("gerente1", "gerente1".toCharArray(), new String[] { "GERENTE" });
		realm.addUser("cliente1", "cliente1".toCharArray(), new String[] { "USUARIO" });
		consultaHoteles = busca("GestionHoteles", IConsultaHotelesRemote.class);
		gestionHoteles = busca("GestionHoteles", IGestionHotelesRemote.class);
		gestionReservas = busca("GestionReservas", IGestionReservasRemote.class);
		consultaReservas = busca("GestionReservas", IConsultaReservasHotelRemote.class);
	}

	/** Cierra el contenedor */
	@AfterAll
	public static void closeContainer() {
		if (ec != null) {
			ec.close();
		}
	}

	/** Cierra la sesión del usuario después de cada prueba */
	@AfterEach
	public void salir() {
		login.logout();
	}

	/** S2.a: sin identificarse funcionan las operaciones públicas y se deniegan las del gerente */
	@Test
	public void testS2a_sinIdentificarse() {
		operacionesPublicas();
		operacionesDeGerenteDenegadas();
	}

	/** S2.b: cliente1, sin el rol GERENTE, tampoco puede usar las del gerente */
	@Test
	public void testS2b_usuarioSinRolGerente() throws Exception {
		login.login("cliente1", "cliente1".toCharArray(), "file", true);
		operacionesPublicas();
		operacionesDeGerenteDenegadas();
	}

	/** S2.c: gerente1 pasa el control de acceso en todas las operaciones */
	@Test
	public void testS2c_gerente() throws Exception {
		login.login("gerente1", "gerente1".toCharArray(), "file", true);
		operacionesPublicas();
		// Pasan el control de accesos: el error ya es el de negocio
		assertThrows(OperacionNoValidaException.class,
				() -> gestionHoteles.anhadirTipoHabitacion(HOTEL, new Habitacion(TipoHabitacion.DOBLE, 50, 1)));
		assertThrows(OperacionNoValidaException.class,
				() -> gestionHoteles.modificarHabitaciones(HOTEL, new ArrayList<Habitacion>()));
		assertThrows(OperacionNoValidaException.class,
				() -> gestionHoteles.eliminarTipoHabitacion(HOTEL, TipoHabitacion.DOBLE));
		assertDoesNotThrow(() -> consultaReservas.reservasHotel(HOTEL));
	}

	/** Las operaciones con @PermitAll no lanzan excepción */
	private void operacionesPublicas() {
		assertDoesNotThrow(() -> consultaHoteles.hotelPorNombre(HOTEL));
		assertDoesNotThrow(() -> consultaHoteles.hotelesPorLocalidad(HOTEL));
		assertDoesNotThrow(() -> gestionReservas.consultarReserva(-1, "44444444D"));
		assertDoesNotThrow(() -> gestionReservas.cancelarReserva(-1, "44444444D"));
	}

	/** Las operaciones del gerente lanzan EJBAccessException */
	private void operacionesDeGerenteDenegadas() {
		assertThrows(EJBAccessException.class,
				() -> gestionHoteles.anhadirTipoHabitacion(HOTEL, new Habitacion(TipoHabitacion.DOBLE, 50, 1)));
		assertThrows(EJBAccessException.class,
				() -> gestionHoteles.modificarHabitaciones(HOTEL, new ArrayList<Habitacion>()));
		assertThrows(EJBAccessException.class,
				() -> gestionHoteles.eliminarTipoHabitacion(HOTEL, TipoHabitacion.DOBLE));
		assertThrows(EJBAccessException.class, () -> consultaReservas.reservasHotel(HOTEL));
	}

	/** Como en ProcesoReservaIT: el nombre del módulo depende de cómo se lance Maven. */
	private static <T> T busca(String bean, Class<T> interfaz) throws NamingException {
		NamingException ultima = null;
		for (String m : new String[] { "UCHotelesBusiness", "UCHotelesBusiness-0_0_1" }) {
			for (String app : new String[] { "", "ejb-app/" }) {
				try {
					return interfaz.cast(
							ec.getContext().lookup("java:global/" + app + m + "/" + bean + "!" + interfaz.getName()));
				} catch (NamingException e) {
					ultima = e;
				}
			}
		}
		throw ultima;
	}
}
