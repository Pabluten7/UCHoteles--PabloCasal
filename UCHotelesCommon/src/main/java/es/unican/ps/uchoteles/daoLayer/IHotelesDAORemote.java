package es.unican.ps.uchoteles.daoLayer;

import jakarta.ejb.Remote;

/** Vista remota de IHotelesDAO. Solo la usan las pruebas de integración, que buscan el EJB por JNDI */
@Remote
public interface IHotelesDAORemote extends IHotelesDAO {

}
