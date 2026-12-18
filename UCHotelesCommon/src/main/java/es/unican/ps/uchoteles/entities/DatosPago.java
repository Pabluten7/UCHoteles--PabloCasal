package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

@SuppressWarnings("serial")
public class DatosPago implements Serializable {

	private Integer id;
	private TipoTarjeta tipo;
	private String numTarjeta;
	private String cvc;
	private int mesCaducidad;
	private int anhoCaducidad;

	public DatosPago() {
	}

	public DatosPago(TipoTarjeta tipo, String numTarjeta, String cvc, int mesCaducidad, int anhoCaducidad) {
		this.tipo = tipo;
		this.numTarjeta = numTarjeta;
		this.cvc = cvc;
		this.mesCaducidad = mesCaducidad;
		this.anhoCaducidad = anhoCaducidad;
	}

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
