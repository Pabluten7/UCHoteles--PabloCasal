package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class HotelesDAO extends DAOGenerico<Hotel> implements IHotelesDAOLocal, IHotelesDAORemote {

	@PersistenceContext(unitName = "UCHotelesPU")
	private EntityManager em;

	public HotelesDAO() {
		super(Hotel.class);
	}

	/** Para las pruebas: recibe el EntityManager en lugar de inyectarlo. */
	public HotelesDAO(EntityManager em) {
		this();
		this.em = em;
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

	@Override
	public Hotel creaHotel(Hotel hotel) throws AccesoDatosException {
		return crea(hotel);
	}

	@Override
	public Hotel modificaHotel(Hotel hotel) throws AccesoDatosException {
		return modifica(hotel);
	}

	@Override
	public Hotel eliminaHotel(Hotel hotel) throws AccesoDatosException {
		return hotel == null ? null : elimina(hotel, hotel.getId());
	}

	@Override
	public Hotel hotelPorId(Integer id) throws AccesoDatosException {
		return porId(id);
	}

	@Override
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException {
		return unico("Hotel.porNombre", "nombre", nombre);
	}

	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException {
		return lista("Hotel.porLocalidad", "localidad", localidad);
	}

	@Override
	public List<Hotel> hoteles() throws AccesoDatosException {
		return lista("Hotel.todos");
	}
}
