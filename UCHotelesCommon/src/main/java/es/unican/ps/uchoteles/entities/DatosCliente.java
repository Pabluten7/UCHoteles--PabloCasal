package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.*;

/** Entidad JPA con los datos del cliente de una reserva (tabla DatosClientes). Se guarda en cascada con la reserva */
@SuppressWarnings("serial")
@Entity
@Table(name = "DatosClientes")
public class DatosCliente implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Column(name = "dni", nullable = false)
	private String dni;
	private String nombre;
	@Column(name = "apellid1")
	private String primerApellido;
	@Column(name = "apellid2")
	private String segundoApellido;
	private String email;

	/** Constructor vacío que necesitan JPA y JSF */
	public DatosCliente() {
	}

	/** Crea los datos del cliente con todos sus campos */
	public DatosCliente(String dni, String nombre, String primerApellido, String segundoApellido, String email) {
		this.dni = dni;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
	}

	/** Getters y setters. Los usan JPA, la capa de negocio y las vistas JSF */
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getPrimerApellido() {
		return primerApellido;
	}

	public void setPrimerApellido(String primerApellido) {
		this.primerApellido = primerApellido;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segundoApellido = segundoApellido;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
