package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.exceptions.AccesoDatosException;

/** Interfaz de negocio para buscar hoteles (CU-01, CU-02 y CU-06). La usa la capa web y la implementa GestionHoteles */
public interface IConsultaHoteles {

	/** Devuelve el hotel con ese nombre, o null si no existe */
	public Hotel hotelPorNombre(String nombre) throws AccesoDatosException;
	/** Devuelve los hoteles de una localidad. Si no hay ninguno, la lista está vacía */
	public List<Hotel> hotelesPorLocalidad(String localidad) throws AccesoDatosException;

}
