package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import jakarta.ejb.Stateless;

@Stateless
public class HotelesDAO implements IHotelesDAOLocal, IHotelesDAORemote {

	private static final String PENDIENTE = "Se implementa en la práctica 3.3";

	@Override
	public Hotel creaHotel(Hotel hotel) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Hotel modificaHotel(Hotel hotel) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Hotel eliminaHotel(Hotel hotel) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Hotel hotelPorId(Integer id) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public Hotel hotelPorNombre(String nombre) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) {
		throw new UnsupportedOperationException(PENDIENTE);
	}

	@Override
	public List<Hotel> hoteles() {
		throw new UnsupportedOperationException(PENDIENTE);
	}
}
