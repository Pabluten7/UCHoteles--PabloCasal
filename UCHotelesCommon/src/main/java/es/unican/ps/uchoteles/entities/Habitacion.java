package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.*;

@SuppressWarnings("serial")
@Entity
@Table(name = "Habitaciones", uniqueConstraints = @UniqueConstraint(columnNames = { "Hotel_FK", "tipo" }))
public class Habitacion implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Enumerated(EnumType.STRING)
	@Column(name = "tipo", nullable = false)
	private TipoHabitacion tipo;
	@Column(name = "precio")
	private double precioPorNoche;
	@Column(name = "dispon")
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
