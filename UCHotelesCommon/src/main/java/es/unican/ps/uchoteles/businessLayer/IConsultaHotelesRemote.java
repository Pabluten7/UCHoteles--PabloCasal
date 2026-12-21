package es.unican.ps.uchoteles.businessLayer;

import jakarta.ejb.Remote;

/** Vista remota de IConsultaHoteles. Solo la usan las pruebas de integración, que buscan el EJB por JNDI */
@Remote
public interface IConsultaHotelesRemote extends IConsultaHoteles {

}
