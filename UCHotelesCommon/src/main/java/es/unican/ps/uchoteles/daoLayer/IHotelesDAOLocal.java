package es.unican.ps.uchoteles.daoLayer;

import jakarta.ejb.Local;

/** Vista local (@Local) de IHotelesDAO. Es la que inyecta la capa de negocio con @EJB */
@Local
public interface IHotelesDAOLocal extends IHotelesDAO {

}
