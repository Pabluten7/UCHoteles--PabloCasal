package es.unican.ps.uchoteles.businessLayer;

import jakarta.ejb.Local;

/** Vista local (@Local) de IGestionHoteles. Es la que inyecta la aplicación con @EJB */
@Local
public interface IGestionHotelesLocal extends IGestionHoteles {

}
