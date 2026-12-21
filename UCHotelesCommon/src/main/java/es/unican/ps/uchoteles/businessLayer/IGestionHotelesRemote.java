package es.unican.ps.uchoteles.businessLayer;

import jakarta.ejb.Remote;

/** Vista remota de IGestionHoteles. Solo la usan las pruebas de integración, que buscan el EJB por JNDI */
@Remote
public interface IGestionHotelesRemote extends IGestionHoteles {

}
