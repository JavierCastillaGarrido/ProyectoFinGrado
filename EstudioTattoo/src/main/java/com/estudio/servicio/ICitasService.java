package com.estudio.servicio;

import java.time.LocalDate;
import java.util.List;

import com.estudio.dtos.CitasDTO;
import com.estudio.dtos.request.CitaRequest;
import com.estudio.seguridad.UsuarioAutenticado;

public interface ICitasService {

	/** Un CLIENTE solo obtiene sus propias citas, sea cual sea el filtro de cliente. */
	List<CitasDTO> buscar(Integer id, LocalDate fecha, Integer cliente, Integer tatuador, Integer tatuaje,
			Boolean activo, UsuarioAutenticado usuario);

	/** Días ocupados de un tatuador (o de todo el estudio si tatuador es null). */
	List<LocalDate> fechasOcupadas(Integer tatuador);

	CitasDTO obtener(Integer id, UsuarioAutenticado usuario);

	CitasDTO crear(CitaRequest datos, UsuarioAutenticado usuario);

	CitasDTO actualizar(CitaRequest datos, UsuarioAutenticado usuario);

	/** Baja lógica: activo = false. */
	void cancelar(Integer id, UsuarioAutenticado usuario);
}
