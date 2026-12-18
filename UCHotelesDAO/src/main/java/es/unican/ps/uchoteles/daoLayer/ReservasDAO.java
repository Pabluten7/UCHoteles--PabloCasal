package es.unican.ps.uchoteles.daoLayer;

import java.util.ArrayList;
import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class ReservasDAO extends DAOGenerico<Reserva> implements IReservasDAOLocal, IReservasDAORemote {

	@PersistenceContext(unitName = "UCHotelesPU")
	private EntityManager em;

	public ReservasDAO() {
		super(Reserva.class);
	}

	/** Para las pruebas: recibe el EntityManager en lugar de inyectarlo. */
	public ReservasDAO(EntityManager em) {
		this();
		this.em = em;
	}

	@Override
	protected EntityManager getEntityManager() {
		return em;
	}

	@Override
	public Reserva creaReserva(Reserva reserva) throws AccesoDatosException {
		return crea(reserva);
	}

	@Override
	public Reserva modificaReserva(Reserva reserva) throws AccesoDatosException {
		return modifica(reserva);
	}

	@Override
	public Reserva eliminaReserva(Reserva reserva) throws AccesoDatosException {
		return reserva == null ? null : elimina(reserva, reserva.getId());
	}

	@Override
	public Reserva reservaPorId(Integer id) throws AccesoDatosException {
		return porId(id);
	}

	@Override
	public List<Reserva> reservasPorHotel(Hotel hotel) throws AccesoDatosException {
		if (hotel == null || hotel.getId() == null) {
			return new ArrayList<Reserva>();
		}
		return lista("Reserva.porHotel", "idHotel", hotel.getId());
	}

	@Override
	public List<Reserva> reservas() throws AccesoDatosException {
		return lista("Reserva.todas");
	}
}
