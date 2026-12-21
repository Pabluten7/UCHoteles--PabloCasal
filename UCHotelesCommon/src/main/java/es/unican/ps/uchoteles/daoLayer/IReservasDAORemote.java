package es.unican.ps.uchoteles.daoLayer;

import jakarta.ejb.Remote;

/** Vista remota de IReservasDAO. Solo la usan las pruebas de integración, que buscan el EJB por JNDI */
@Remote
public interface IReservasDAORemote extends IReservasDAO {

}
