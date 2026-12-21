package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** EJB sin estado de la capa DAO para los hoteles. Implementa IHotelesDAO con JPA y lo usa la capa de negocio */
@Stateless
public class HotelesDAO extends DAOGenerico<Hotel> implements IHotelesDAOLocal, IHotelesDAORemote {

	@PersistenceContext(unitName = "UCHotelesPU")
	private EntityManager em;

	/** Constructor que usa el contenedor. El EntityManager lo inyecta @PersistenceContext */
	public HotelesDAO() {
		super(Hotel.class);
	}

	/** Para las pruebas: recibe el EntityManager en lugar de inyectarlo. */
	public HotelesDAO(EntityManager em) {
		this();
		this.em = em;
	}

	/** Devuelve el EntityManager para las operaciones de DAOGenerico */
	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

	/** Guarda un hotel nuevo con sus habitaciones */
	@Override
	public Hotel creaHotel(Hotel hotel) throws AccesoDatosException {
		return crea(hotel);
	}

	/** Guarda los cambios del hotel y de sus habitaciones */
	@Override
	public Hotel modificaHotel(Hotel hotel) throws AccesoDatosException {
		return modifica(hotel);
	}

	/** Borra el hotel y lo devuelve */
	@Override
	public Hotel eliminaHotel(Hotel hotel) throws AccesoDatosException {
		return hotel == null ? null : elimina(hotel.getId());
	}

	/** Busca el hotel por su id */
	@Override
	public Hotel hotelPorId(Integer id) throws AccesoDatosException {
		return porId(id);
	}

	/** Consulta Hotel.porNombre */
	@Override
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException {
		return unico("Hotel.porNombre", "nombre", nombre);
	}

	/** Consulta Hotel.porLocalidad */
	@Override
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException {
		return lista("Hotel.porLocalidad", "localidad", localidad);
	}

	/** Consulta Hotel.todos */
	@Override
	public List<Hotel> hoteles() throws AccesoDatosException {
		return lista("Hotel.todos");
	}
}
