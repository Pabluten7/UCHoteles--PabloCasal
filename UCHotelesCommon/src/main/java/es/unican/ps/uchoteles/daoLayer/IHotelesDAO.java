package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

/** Interfaz de la capa DAO para los hoteles (con sus habitaciones). La usa la capa de negocio y la implementa HotelesDAO */
public interface IHotelesDAO {

	/** Guarda un hotel nuevo */
	public Hotel creaHotel(Hotel hotel) throws AccesoDatosException;
	/** Guarda los cambios de un hotel */
	public Hotel modificaHotel(Hotel hotel) throws AccesoDatosException;
	/** Borra un hotel y devuelve el hotel borrado */
	public Hotel eliminaHotel(Hotel hotel) throws AccesoDatosException;
	/** Busca un hotel por su id, o null si no existe */
	public Hotel hotelPorId(Integer id) throws AccesoDatosException;
	/** Busca un hotel por su nombre, o null si no existe */
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException;
	/** Devuelve los hoteles de una localidad ordenados por nombre */
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException;
	/** Devuelve todos los hoteles */
	public List<Hotel> hoteles() throws AccesoDatosException;

}
