package es.unican.ps.uchoteles.entities;

import java.io.Serializable;

import jakarta.persistence.*;

/** Entidad JPA con un tipo de habitación de un hotel: precio y cuántas tiene (tabla Habitaciones). Es parte del hotel */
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

	/** Constructor vacío que necesita JPA */
	public Habitacion() {
	}

	/** Crea un tipo de habitación con su precio por noche y las disponibles */
	public Habitacion(TipoHabitacion tipo, double precioPorNoche, int disponibles) {
		this.tipo = tipo;
		this.precioPorNoche = precioPorNoche;
		this.disponibles = disponibles;
	}

	/** Getters y setters. Los usan JPA, la capa de negocio y las vistas JSF */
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
