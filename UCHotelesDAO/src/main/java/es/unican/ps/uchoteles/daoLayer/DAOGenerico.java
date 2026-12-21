package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.exceptions.AccesoDatosException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

/**
 * Operaciones CRUD comunes a todos los DAO, independientes de la entidad.
 * Solo usa la API estándar de JPA, así que no depende de la aplicación ni del
 * proveedor de persistencia. Cada DAO concreto indica su EntityManager.
 * <p>
 * Cualquier fallo de la capa de persistencia (PersistenceException de JPA o
 * excepciones propias del proveedor, como las de EclipseLink, que no siempre
 * heredan de PersistenceException) se traduce a AccesoDatosException (S20).
 *
 * @param <T> clase entidad que gestiona el DAO
 */
public abstract class DAOGenerico<T> {

	private final Class<T> claseEntidad;

	/** Guarda la clase de la entidad, que hace falta para find y para las consultas */
	protected DAOGenerico(Class<T> claseEntidad) {
		this.claseEntidad = claseEntidad;
	}

	/** EntityManager con el que trabaja el DAO. */
	protected abstract EntityManager getEntityManager();

	/** Guarda una entidad nueva y la devuelve ya con su id */
	protected T crea(T entidad) throws AccesoDatosException {
		try {
			EntityManager em = getEntityManager();
			T guardada = em.merge(entidad);
			em.flush();
			return guardada;
		} catch (RuntimeException e) {
			throw new AccesoDatosException(e);
		}
	}

	/** Guarda los cambios de una entidad */
	protected T modifica(T entidad) throws AccesoDatosException {
		try {
			EntityManager em = getEntityManager();
			T modificada = em.merge(entidad);
			em.flush();
			return modificada;
		} catch (RuntimeException e) {
			throw new AccesoDatosException(e);
		}
	}

	/** Borra la entidad con ese id y la devuelve, o null si no existía */
	protected T elimina(Object id) throws AccesoDatosException {
		try {
			EntityManager em = getEntityManager();
			T gestionada = id == null ? null : em.find(claseEntidad, id);
			if (gestionada == null) {
				return null;
			}
			em.remove(gestionada);
			em.flush();
			return gestionada;
		} catch (RuntimeException e) {
			throw new AccesoDatosException(e);
		}
	}

	/** Busca una entidad por su id, o null si no existe */
	protected T porId(Object id) throws AccesoDatosException {
		if (id == null) {
			return null;
		}
		try {
			return getEntityManager().find(claseEntidad, id);
		} catch (RuntimeException e) {
			throw new AccesoDatosException(e);
		}
	}

	/** Ejecuta una consulta con nombre y devuelve todos los resultados. */
	protected List<T> lista(String nombreConsulta, Object... parametros) throws AccesoDatosException {
		try {
			return consulta(nombreConsulta, parametros).getResultList();
		} catch (RuntimeException e) {
			throw new AccesoDatosException(e);
		}
	}

	/** Ejecuta una consulta con nombre y devuelve el primer resultado, o null si no hay. */
	protected T unico(String nombreConsulta, Object... parametros) throws AccesoDatosException {
		List<T> resultado = lista(nombreConsulta, parametros);
		return resultado.isEmpty() ? null : resultado.get(0);
	}

	/** parametros: pares nombre, valor. */
	private TypedQuery<T> consulta(String nombreConsulta, Object... parametros) {
		TypedQuery<T> q = getEntityManager().createNamedQuery(nombreConsulta, claseEntidad);
		for (int i = 0; i + 1 < parametros.length; i += 2) {
			q.setParameter((String) parametros[i], parametros[i + 1]);
		}
		return q;
	}
}
