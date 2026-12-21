package es.unican.ps.uchoteles.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Comprueba el control de accesos de la capa web (práctica 3.5) sobre la
 * aplicación desplegada. Necesita los usuarios gerente1 (grupo GERENTE) y
 * cliente1 (grupo USUARIO) en el realm file de GlassFish.
 */
public class SeguridadIT {

	private static final String URL = System.getProperty("uchoteles.url", "http://localhost:8081/UCHoteles/");

	private WebDriver driver;

	@BeforeEach
	public void inicializa() {
		ChromeOptions opciones = new ChromeOptions();
		// El certificado de GlassFish es autofirmado
		opciones.setAcceptInsecureCerts(true);
		if (Boolean.getBoolean("headless")) {
			opciones.addArguments("--headless=new");
		}
		driver = new ChromeDriver(opciones);
	}

	@AfterEach
	public void cerrarNavegador() {
		driver.quit();
	}

	@Test
	public void testS1a_sinIdentificarsePideUsuarioPorHttps() {
		driver.get(URL + "gerente/gerente.xhtml");
		esperarPagina("Acceso de gerentes");
		assertTrue(driver.getCurrentUrl().startsWith("https://"), driver.getCurrentUrl());
	}

	@Test
	public void testS1b_gerenteEntra() {
		entrar("gerente1", "gerente1");
		esperarPagina("Gestión de hoteles");
		assertEquals("gerente1", driver.findElement(By.id("usuario")).getText());
	}

	@Test
	public void testS1c_contrasenhaIncorrecta() {
		entrar("gerente1", "otra");
		esperarPagina("Error de acceso");
		assertEquals("Usuario o contraseña incorrectos", driver.findElement(By.id("errorAcceso")).getText());
	}

	@Test
	public void testS1d_usuarioSinRolGerente() {
		entrar("cliente1", "cliente1");
		new WebDriverWait(driver, Duration.ofSeconds(15))
				.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "403"));
		assertTrue(driver.findElements(By.id("usuario")).isEmpty());
	}

	@Test
	public void testS1e_reservarNoPideUsuario() {
		driver.get(URL);
		esperarPagina("Central de Reservas");
	}

	private void entrar(String usuario, String contrasenha) {
		driver.get(URL);
		driver.findElement(By.id("accesoGerentes")).click();
		esperarPagina("Acceso de gerentes");
		driver.findElement(By.id("j_username")).sendKeys(usuario);
		driver.findElement(By.id("j_password")).sendKeys(contrasenha);
		driver.findElement(By.id("btnEntrar")).click();
	}

	private void esperarPagina(String titulo) {
		new WebDriverWait(driver, Duration.ofSeconds(15))
				.until(ExpectedConditions.textToBe(By.tagName("h1"), titulo));
	}
}
