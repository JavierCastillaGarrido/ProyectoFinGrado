package com.estudio.servicio;

import java.util.List;

import com.estudio.dtos.TatuadoresDTO;
import com.estudio.dtos.request.TatuadorRequest;

public interface ITatuadoresService {

	List<TatuadoresDTO> buscar(Integer id, String nombre, String apellidos, String email, String especialidad,
			String descripcion, Boolean activo);

	TatuadoresDTO obtener(Integer id);

	TatuadoresDTO crear(TatuadorRequest datos);

	TatuadoresDTO actualizar(TatuadorRequest datos);

	/** Baja lógica: activo = false. */
	void desactivar(Integer id);
}
