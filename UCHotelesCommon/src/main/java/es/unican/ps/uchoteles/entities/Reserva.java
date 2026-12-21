package es.unican.ps.uchoteles.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@SuppressWarnings("serial")
@Entity
@Table(name = "Reservas")
@NamedQueries({
	@NamedQuery(name = "Reserva.porHotel", query = "SELECT r FROM Reserva r WHERE r.hotel.id = :idHotel ORDER BY r.id"),
	@NamedQuery(name = "Reserva.todas", query = "SELECT r FROM Reserva r ORDER BY r.id")
})
/** Entidad JPA de una reserva con sus líneas, el cliente y el pago (tabla Reservas). Las consultas con nombre las usa ReservasDAO */
public class Reserva implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Column(name = "fEntrada", nullable = false)
	private LocalDate fechaEntrada;
	@Column(name = "fSalida", nullable = false)
	private LocalDate fechaSalida;
	@ManyToOne(optional = false)
	@JoinColumn(name = "Hotel_FK", nullable = false)
	private Hotel hotel;
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "Reserva_FK")
	private List<ReservaTipoHabitacion> tiposHabitacion = new ArrayList<ReservaTipoHabitacion>();
	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "DatosCliente_FK")
	private DatosCliente cliente;
	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "DatosPago_FK")
	private DatosPago datosPago;

	/** Constructor vacío que necesita JPA */
	public Reserva() {
	}

	/** Crea una reserva de un hotel para unas fechas */
	public Reserva(Hotel hotel, LocalDate fechaEntrada, LocalDate fechaSalida) {
		this.hotel = hotel;
		this.fechaEntrada = fechaEntrada;
		this.fechaSalida = fechaSalida;
	}

	/** Número de noches de la reserva (el día de salida no cuenta) */
	public int numNoches() {
		return (int) ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
	}

	/** Importe derivado (S3): precio por noche de cada línea × habitaciones × noches */
	public double getImporte() {
		double precioNoche = 0;
		for (ReservaTipoHabitacion rth : tiposHabitacion) {
			precioNoche += rth.getNumHabitaciones() * rth.getPrecioPorNoche();
		}
		return precioNoche * numNoches();
	}

	/** Getters y setters. Los usan JPA, la capa de negocio y las vistas JSF */
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public LocalDate getFechaEntrada() {
		return fechaEntrada;
	}

	public void setFechaEntrada(LocalDate fechaEntrada) {
		this.fechaEntrada = fechaEntrada;
	}

	public LocalDate getFechaSalida() {
		return fechaSalida;
	}

	public void setFechaSalida(LocalDate fechaSalida) {
		this.fechaSalida = fechaSalida;
	}

	public Hotel getHotel() {
		return hotel;
	}

	public void setHotel(Hotel hotel) {
		this.hotel = hotel;
	}

	public List<ReservaTipoHabitacion> getTiposHabitacion() {
		return tiposHabitacion;
	}

	public void setTiposHabitacion(List<ReservaTipoHabitacion> tiposHabitacion) {
		this.tiposHabitacion = tiposHabitacion;
	}

	public DatosCliente getCliente() {
		return cliente;
	}

	public void setCliente(DatosCliente cliente) {
		this.cliente = cliente;
	}

	public DatosPago getDatosPago() {
		return datosPago;
	}

	public void setDatosPago(DatosPago datosPago) {
		this.datosPago = datosPago;
	}
}
