package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

public interface IHotelesDAO {

	public Hotel creaHotel(Hotel hotel) throws AccesoDatosException;
	public Hotel modificaHotel(Hotel hotel) throws AccesoDatosException;
	public Hotel eliminaHotel(Hotel hotel) throws AccesoDatosException;
	public Hotel hotelPorId(Integer id) throws AccesoDatosException;
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException;
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException;
	public List<Hotel> hoteles() throws AccesoDatosException;

}
