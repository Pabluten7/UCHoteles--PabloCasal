package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

public interface IConsultaHoteles {

	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException;
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException;

}
