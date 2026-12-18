package es.unican.ps.uchoteles.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")
public class Reserva implements Serializable {

	private Integer id;
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private Hotel hotel;
	private List<ReservaTipoHabitacion> tiposHabitacion = new ArrayList<ReservaTipoHabitacion>();
	private DatosCliente cliente;
	private DatosPago datosPago;

	public Reserva() {
	}

	public Reserva(Hotel hotel, LocalDate fechaEntrada, LocalDate fechaSalida) {
		this.hotel = hotel;
		this.fechaEntrada = fechaEntrada;
		this.fechaSalida = fechaSalida;
	}

	public int numNoches() {
		return (int) ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
	}

	public double getImporte() {
		double precioNoche = 0;
		for (ReservaTipoHabitacion rth : tiposHabitacion) {
			precioNoche += rth.getNumHabitaciones() * rth.getPrecioPorNoche();
		}
		return precioNoche * numNoches();
	}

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
