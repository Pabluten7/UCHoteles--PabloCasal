package es.unican.ps.uchoteles.businessLayer;

import jakarta.ejb.Local;

/** Vista local (@Local) de IRealizarReserva. Es la que inyecta la aplicación con @EJB */
@Local
public interface IRealizarReservaLocal extends IRealizarReserva {

}
