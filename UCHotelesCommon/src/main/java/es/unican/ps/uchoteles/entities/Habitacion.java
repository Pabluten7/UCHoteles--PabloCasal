package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

@SuppressWarnings("serial")
public class Habitacion implements Serializable {

	private Integer id;
	private TipoHabitacion tipo;
	private double precioPorNoche;
	private int disponibles;

	public Habitacion() {
	}

	public Habitacion(TipoHabitacion tipo, double precioPorNoche, int disponibles) {
		this.tipo = tipo;
		this.precioPorNoche = precioPorNoche;
		this.disponibles = disponibles;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public TipoHabitacion getTipo() {
		return tipo;
	}

	public void setTipo(TipoHabitacion tipo) {
		this.tipo = tipo;
	}

	public double getPrecioPorNoche() {
		return precioPorNoche;
	}

	public void setPrecioPorNoche(double precioPorNoche) {
		this.precioPorNoche = precioPorNoche;
	}

	public int getDisponibles() {
		return disponibles;
	}

	public void setDisponibles(int disponibles) {
		this.disponibles = disponibles;
	}
}
