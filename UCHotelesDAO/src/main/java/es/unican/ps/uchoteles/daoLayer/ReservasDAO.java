package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import jakarta.ejb.Stateless;

@Stateless
public class ReservasDAO implements IReservasDAOLocal, IReservasDAORemote {

	private static final String PENDIENTE = "Se implementa en la práctica 3.3";

	@Override
	public Reserva creaReserva(Reserva reserva) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Reserva modificaReserva(Reserva reserva) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Reserva eliminaReserva(Reserva reserva) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Reserva reservaPorId(Integer id) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public List<Reserva> reservasPorHotel(Hotel hotel) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public List<Reserva> reservas() {
		throw new UnsupportedOperationException(PENDIENTE);
	}
}
