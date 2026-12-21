package es.unican.ps.uchoteles.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Pruebas de aceptación del caso de uso Reservar (casos A1.a-A1.e y A1.g del plan
 * de pruebas) automatizadas con Selenium sobre la aplicación desplegada.
 * <p>
 * Antes de cada caso se carga el Anexo 1 en la base de datos (anexo1.sql).
 * Requisitos: GlassFish con UCHoteles.ear desplegado, MySQL y Google Chrome. Con
 * -Dheadless=true no se abre la ventana del navegador.
 */
public class ReservarIT {

	private static final String URL = System.getProperty("uchoteles.url", "http://localhost:8081/UCHoteles/");
	private static final String BD = "jdbc:mysql://localhost:3306/uchoteles?useSSL=false&allowPublicKeyRetrieval=true";
	private static final LocalDate D = LocalDate.now().plusDays(30);

	private final List<WebDriver> navegadores = new ArrayList<WebDriver>();
	private WebDriver driver;

	/** Antes de cada prueba deja la base de datos como en el Anexo y abre Chrome */
	@BeforeEach
	public void inicializa() throws Exception {
		cargarAnexo1();
		driver = abrirNavegador();
	}

	/** Cierra todos los navegadores abiertos en la prueba */
	@AfterEach
	public void cerrarNavegadores() {
		for (WebDriver n : navegadores) {
			n.quit();
		}
	}

	/** A1.a: reserva de dos tipos buscando el hotel por nombre. Comprueba libres, importe y lo que queda en la base de datos */
	@Test
	public void testA1a_reservaVariosTiposBuscandoPorNombre() throws Exception {
		consultarPorNombre(driver, "Hotel Sardinero", D, D.plusDays(3));
		esperarPagina(driver, "Disponibilidad de habitaciones");
		// SUITE no aparece: tiene 0 libres
		assertEquals(2, filas(driver).size());
		compruebaLinea(driver, "INDIVIDUAL", "2", "60,00 €");
		compruebaLinea(driver, "DOBLE", "1", "90,00 €");

		pedir(driver, "DOBLE", 1);
		pedir(driver, "INDIVIDUAL", 1);
		reservar(driver);
		esperarPagina(driver, "Datos de la reserva");
		assertEquals("450,00 €", texto(driver, "datos:importe"));

		enviarC1(driver);
		esperarPagina(driver, "Confirmación de la reserva");
		assertEquals("5", texto(driver, "confirmacion:idReserva"));

		// Lo que ha quedado guardado
		assertEquals(5, numReservas());
		assertEquals("Hotel Sardinero|" + D + "|" + D.plusDays(3) + "|44444444D|Laura|Ruiz|Gómez|laura@correo.es"
				+ "|VISA|4111111111111111|123|12|2030",
				consulta("SELECT CONCAT_WS('|', h.nombre, r.fEntrada, r.fSalida, c.dni, c.nombre, c.apellid1, "
						+ "c.apellid2, c.email, p.tipo, p.numTarj, p.cvc, p.mesCad, p.anhoCad) FROM Reservas r "
						+ "JOIN Hoteles h ON h.ID = r.Hotel_FK JOIN DatosClientes c ON c.ID = r.DatosCliente_FK "
						+ "JOIN DatosPagos p ON p.ID = r.DatosPago_FK WHERE r.ID = 5"));
		assertEquals("DOBLE x1 a 90, INDIVIDUAL x1 a 60",
				consulta("SELECT GROUP_CONCAT(CONCAT(h.tipo, ' x', l.numHab, ' a ', l.precio) ORDER BY h.tipo "
						+ "SEPARATOR ', ') FROM ReservasTipoHabitacion l JOIN Habitaciones h "
						+ "ON h.ID = l.Habitacion_FK WHERE l.Reserva_FK = 5"));
	}

	/** A1.b: reserva buscando por localidad, con entrada el mismo día que termina otra reserva */
	@Test
	public void testA1b_reservaBuscandoPorLocalidadElDiaQueTerminaOtra() throws Exception {
		buscar(driver, "", "Santander");
		esperarPagina(driver, "Lista de hoteles");
		List<WebElement> hoteles = driver.findElements(By.cssSelector("[id='hoteles:tabla'] tbody tr"));
		assertEquals(2, hoteles.size());
		String lista = texto(driver, "hoteles:tabla");
		assertTrue(lista.contains("Hotel Sardinero 4 estrellas Plaza de Italia 1"), lista);
		assertTrue(lista.contains("Hotel Bahía 3 estrellas Avenida Alfonso XIII 6"), lista);

		consultar(driver, "Hotel Bahía", D.plusDays(2), D.plusDays(4));
		esperarPagina(driver, "Disponibilidad de habitaciones");
		assertEquals(1, filas(driver).size());
		compruebaLinea(driver, "DOBLE", "3", "80,00 €");

		pedir(driver, "DOBLE", 3);
		reservar(driver);
		esperarPagina(driver, "Datos de la reserva");
		assertEquals("480,00 €", texto(driver, "datos:importe"));

		enviarC1(driver);
		esperarPagina(driver, "Confirmación de la reserva");
		assertEquals("5", texto(driver, "confirmacion:idReserva"));
		assertEquals(5, numReservas());
	}

	/** A1.c: sin habitaciones libres sale "No hay disponibilidad, pruebe otras fechas" */
	@Test
	public void testA1c_sinDisponibilidad() throws Exception {
		consultarPorNombre(driver, "Hotel Bahía", D, D.plusDays(2));
		esperarMensaje(driver, "No hay disponibilidad, pruebe otras fechas");
	}

	/** A1.d: pedir más habitaciones de las libres da error y no se guarda nada */
	@Test
	public void testA1d_masHabitacionesDeLasLibres() throws Exception {
		consultarPorNombre(driver, "Hotel Sardinero", D, D.plusDays(3));
		esperarPagina(driver, "Disponibilidad de habitaciones");
		pedir(driver, "DOBLE", 2);
		reservar(driver);
		esperarMensaje(driver, "Habitación de tipo DOBLE no disponible");
		assertEquals(4, numReservas());
	}

	/** A1.e: dos navegadores eligen la última DOBLE; el segundo en confirmar recibe el error (S2) */
	@Test
	public void testA1e_otroClienteReservaAntes() throws Exception {
		WebDriver n1 = driver;
		WebDriver n2 = abrirNavegador();
		for (WebDriver n : navegadores) {
			consultarPorNombre(n, "Hotel Sardinero", D, D.plusDays(3));
			esperarPagina(n, "Disponibilidad de habitaciones");
			pedir(n, "DOBLE", 1);
			reservar(n);
			esperarPagina(n, "Datos de la reserva");
			assertEquals("270,00 €", texto(n, "datos:importe"));
		}

		enviarC1(n1);
		esperarPagina(n1, "Confirmación de la reserva");
		assertEquals("5", texto(n1, "confirmacion:idReserva"));

		enviar(n2, "55555555E", "Mario", "Sanz", "Díaz", "mario@correo.es", "4000000000000002", "321", "1", "2031");
		esperarMensaje(n2, "Habitación de tipo DOBLE no disponible");
		assertEquals(5, numReservas());
	}

	/** A1.g: entrada igual a la salida da "Operación no válida: fechas no válidas" */
	@Test
	public void testA1g_fechasNoValidas() throws Exception {
		consultarPorNombre(driver, "Hotel Sardinero", D.plusDays(3), D.plusDays(3));
		esperarMensaje(driver, "Operación no válida: fechas no válidas");
		assertTrue(driver.findElements(By.id("disponibilidad:tabla")).isEmpty());
	}

	// ------------------------------------------------- Acciones del usuario --

	/** Abre un Chrome (sin ventana si se pasa -Dheadless=true) */
	private WebDriver abrirNavegador() {
		ChromeOptions opciones = new ChromeOptions();
		if (Boolean.getBoolean("headless")) {
			opciones.addArguments("--headless=new");
		}
		WebDriver navegador = new ChromeDriver(opciones);
		navegadores.add(navegador);
		return navegador;
	}

	/** Rellena el formulario de index y pulsa Buscar */
	private void buscar(WebDriver n, String nombre, String localidad) {
		n.get(URL);
		escribir(n, "buscar:nombre", nombre);
		escribir(n, "buscar:localidad", localidad);
		n.findElement(By.id("buscar:btnBuscar")).click();
	}

	/** Pone las fechas y pulsa Consultar disponibilidad en la fila del hotel */
	private void consultar(WebDriver n, String hotel, LocalDate entrada, LocalDate salida) {
		escribirFecha(n, "hoteles:entrada", entrada);
		escribirFecha(n, "hoteles:salida", salida);
		n.findElement(By.xpath("//table[@id='hoteles:tabla']/tbody/tr[td[1]='" + hotel
				+ "']//input[@value='Consultar disponibilidad']")).click();
	}

	/** Busca el hotel por nombre y consulta su disponibilidad */
	private void consultarPorNombre(WebDriver n, String hotel, LocalDate entrada, LocalDate salida) {
		buscar(n, hotel, "");
		esperarPagina(n, "Lista de hoteles");
		consultar(n, hotel, entrada, salida);
	}

	/** Escribe cuántas habitaciones se quieren de un tipo */
	private void pedir(WebDriver n, String tipo, int numHabitaciones) {
		WebElement campo = fila(n, tipo).findElement(By.tagName("input"));
		campo.clear();
		campo.sendKeys(String.valueOf(numHabitaciones));
	}

	/** Pulsa el botón Reservar */
	private void reservar(WebDriver n) {
		n.findElement(By.id("disponibilidad:btnReservar")).click();
	}

	/** Datos del cliente C1 del plan de pruebas. */
	private void enviarC1(WebDriver n) {
		enviar(n, "44444444D", "Laura", "Ruiz", "Gómez", "laura@correo.es", "4111111111111111", "123", "12", "2030");
	}

	/** Rellena los datos del cliente y de la tarjeta y pulsa Enviar */
	private void enviar(WebDriver n, String dni, String nombre, String apellido1, String apellido2, String email,
			String numTarjeta, String cvc, String mes, String anho) {
		escribir(n, "datos:nombre", nombre);
		escribir(n, "datos:apellido1", apellido1);
		escribir(n, "datos:apellido2", apellido2);
		escribir(n, "datos:dni", dni);
		escribir(n, "datos:email", email);
		new Select(n.findElement(By.id("datos:tipo"))).selectByValue("VISA");
		escribir(n, "datos:numTarjeta", numTarjeta);
		escribir(n, "datos:cvc", cvc);
		escribir(n, "datos:mes", mes);
		escribir(n, "datos:anho", anho);
		n.findElement(By.id("datos:btnEnviar")).click();
	}

	/** Borra el campo y escribe el valor */
	private void escribir(WebDriver n, String id, String valor) {
		WebElement campo = n.findElement(By.id(id));
		campo.clear();
		campo.sendKeys(valor);
	}

	/** El orden al teclear en un campo de fecha depende del idioma del navegador: se pone el valor. */
	private void escribirFecha(WebDriver n, String id, LocalDate fecha) {
		((JavascriptExecutor) n).executeScript("arguments[0].value = arguments[1]", n.findElement(By.id(id)),
				fecha.toString());
	}

	// ------------------------------------------------------- Comprobaciones --

	/** Espera a que el título h1 de la página sea el indicado */
	private void esperarPagina(WebDriver n, String titulo) {
		new WebDriverWait(n, Duration.ofSeconds(15))
				.until(ExpectedConditions.textToBe(By.tagName("h1"), titulo));
	}

	/** Espera a que aparezca el mensaje de error indicado */
	private void esperarMensaje(WebDriver n, String mensaje) {
		new WebDriverWait(n, Duration.ofSeconds(15))
				.until(ExpectedConditions.textToBe(By.id("mensajes"), mensaje));
	}

	/** Texto de un elemento por su id */
	private String texto(WebDriver n, String id) {
		return n.findElement(By.id(id)).getText();
	}

	/** Filas de la tabla de disponibilidad */
	private List<WebElement> filas(WebDriver n) {
		return n.findElements(By.cssSelector("[id='disponibilidad:tabla'] tbody tr"));
	}

	/** Fila de la tabla de disponibilidad de un tipo de habitación */
	private WebElement fila(WebDriver n, String tipo) {
		return n.findElement(By.xpath("//table[@id='disponibilidad:tabla']/tbody/tr[td[1]='" + tipo + "']"));
	}

	/** Comprueba las libres y el precio de un tipo en la tabla */
	private void compruebaLinea(WebDriver n, String tipo, String libres, String precio) {
		List<WebElement> celdas = fila(n, tipo).findElements(By.tagName("td"));
		assertEquals(libres, celdas.get(1).getText());
		assertEquals(precio, celdas.get(2).getText());
	}

	// -------------------------------------------------------- Base de datos --

	/** Conexión JDBC con la base de datos de la aplicación */
	private static Connection conectar() throws Exception {
		return DriverManager.getConnection(BD, "root", "root");
	}

	/** Ejecuta anexo1.sql para dejar la base de datos con los datos del plan de pruebas */
	private static void cargarAnexo1() throws Exception {
		String sql;
		try (InputStream in = ReservarIT.class.getResourceAsStream("/anexo1.sql")) {
			sql = new String(in.readAllBytes(), StandardCharsets.UTF_8).replaceAll("(?m)^--.*$", "");
		}
		try (Connection c = conectar(); Statement s = c.createStatement()) {
			for (String sentencia : sql.split(";")) {
				if (!sentencia.isBlank()) {
					s.execute(sentencia);
				}
			}
		}
	}

	/** Ejecuta una consulta SQL y devuelve el primer valor */
	private static String consulta(String sql) throws Exception {
		try (Connection c = conectar(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
			r.next();
			return r.getString(1);
		}
	}

	/** Número de reservas guardadas */
	private static int numReservas() throws Exception {
		return Integer.parseInt(consulta("SELECT COUNT(*) FROM Reservas"));
	}
}
