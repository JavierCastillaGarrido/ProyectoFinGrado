package com.estudio.servicio;

import java.util.List;

import com.estudio.dtos.TatuajesDTO;
import com.estudio.dtos.request.TatuajeRequest;
import com.estudio.seguridad.UsuarioAutenticado;

public interface ITatuajesService {

	List<TatuajesDTO> buscar(Integer id, String descripcion, Integer color, Double tamanoMin, Double precioMin);

	TatuajesDTO obtener(Integer id);

	/** Un CLIENTE queda como creador; un ADMIN crea tatuajes de catálogo (sin creador). */
	TatuajesDTO crear(TatuajeRequest datos, UsuarioAutenticado usuario);

	TatuajesDTO actualizar(TatuajeRequest datos, UsuarioAutenticado usuario);

	double calcularPrecio(int color, double tamano);
}
