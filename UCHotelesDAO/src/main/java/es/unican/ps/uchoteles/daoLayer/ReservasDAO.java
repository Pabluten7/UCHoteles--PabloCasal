package es.unican.ps.uchoteles.daoLayer;

import java.util.ArrayList;
import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** EJB sin estado de la capa DAO para las reservas. Implementa IReservasDAO con JPA y lo usa la capa de negocio */
@Stateless
public class ReservasDAO extends DAOGenerico<Reserva> implements IReservasDAOLocal, IReservasDAORemote {

	@PersistenceContext(unitName = "UCHotelesPU")
	private EntityManager em;

	/** Constructor que usa el contenedor. El EntityManager lo inyecta @PersistenceContext */
	public ReservasDAO() {
		super(Reserva.class);
	}

	/** Para las pruebas: recibe el EntityManager en lugar de inyectarlo. */
	public ReservasDAO(EntityManager em) {
		this();
		this.em = em;
	}

	/** Devuelve el EntityManager para las operaciones de DAOGenerico */
	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

	/** Guarda una reserva nueva con sus líneas, cliente y pago */
	@Override
	public Reserva creaReserva(Reserva reserva) throws AccesoDatosException {
		return crea(reserva);
	}

	/** Guarda los cambios de una reserva */
	@Override
	public Reserva modificaReserva(Reserva reserva) throws AccesoDatosException {
		return modifica(reserva);
	}

	/** Borra la reserva y la devuelve */
	@Override
	public Reserva eliminaReserva(Reserva reserva) throws AccesoDatosException {
		return reserva == null ? null : elimina(reserva.getId());
	}

	/** Busca la reserva por su id */
	@Override
	public Reserva reservaPorId(Integer id) throws AccesoDatosException {
		return porId(id);
	}

	/** Consulta Reserva.porHotel. Un hotel sin guardar no tiene reservas */
	@Override
	public List<Reserva> reservasPorHotel(Hotel hotel) throws AccesoDatosException {
		if (hotel == null || hotel.getId() == null) {
			return new ArrayList<Reserva>();
		}
		return lista("Reserva.porHotel", "idHotel", hotel.getId());
	}

	/** Consulta Reserva.todas */
	@Override
	public List<Reserva> reservas() throws AccesoDatosException {
		return lista("Reserva.todas");
	}
}
