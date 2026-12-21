package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.*;

/** Entidad JPA con los datos de la tarjeta de una reserva (tabla DatosPagos). Se guarda en cascada con la reserva */
@SuppressWarnings("serial")
@Entity
@Table(name = "DatosPagos")
public class DatosPago implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Enumerated(EnumType.STRING)
	@Column(name = "tipo")
	private TipoTarjeta tipo;
	@Column(name = "numTarj")
	private String numTarjeta;
	private String cvc;
	@Column(name = "mesCad")
	private int mesCaducidad;
	@Column(name = "anhoCad")
	private int anhoCaducidad;

	/** Constructor vacío que necesitan JPA y JSF */
	public DatosPago() {
	}

	/** Crea los datos de pago con todos sus campos */
	public DatosPago(TipoTarjeta tipo, String numTarjeta, String cvc, int mesCaducidad, int anhoCaducidad) {
		this.tipo = tipo;
		this.numTarjeta = numTarjeta;
		this.cvc = cvc;
		this.mesCaducidad = mesCaducidad;
		this.anhoCaducidad = anhoCaducidad;
	}

	/** Getters y setters. Los usan JPA, la capa de negocio y las vistas JSF */
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public TipoTarjeta getTipo() {
		return tipo;
	}

	public void setTipo(TipoTarjeta tipo) {
		this.tipo = tipo;
	}

	public String getNumTarjeta() {
		return numTarjeta;
	}

	public void setNumTarjeta(String numTarjeta) {
		this.numTarjeta = numTarjeta;
	}

	public String getCvc() {
		return cvc;
	}

	public void setCvc(String cvc) {
		this.cvc = cvc;
	}

	public int getMesCaducidad() {
		return mesCaducidad;
	}

	public void setMesCaducidad(int mesCaducidad) {
		this.mesCaducidad = mesCaducidad;
	}

	public int getAnhoCaducidad() {
		return anhoCaducidad;
	}

	public void setAnhoCaducidad(int anhoCaducidad) {
		this.anhoCaducidad = anhoCaducidad;
	}
}
