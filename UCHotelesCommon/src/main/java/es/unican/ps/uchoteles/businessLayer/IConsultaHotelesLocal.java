package es.unican.ps.uchoteles.businessLayer;

import jakarta.ejb.Local;

/** Vista local (@Local) de IConsultaHoteles. Es la que inyecta la aplicación con @EJB */
@Local
public interface IConsultaHotelesLocal extends IConsultaHoteles {

}
