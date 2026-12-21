package es.unican.ps.uchoteles.businessLayer;

import jakarta.ejb.Remote;

/** Vista remota de IConsultaReservasHotel. Solo la usan las pruebas de integración, que buscan el EJB por JNDI */
@Remote
public interface IConsultaReservasHotelRemote extends IConsultaReservasHotel {

}
