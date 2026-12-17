package com.estudio.dtos;

import com.estudio.entities.TatuadoresEntity;

public record TatuadoresDTO(
		Integer idTatuadores,
		String nombre,
		String apellidos,
		String email,
		String especialidad,
		String descripcion,
		Boolean activo) {

	public static TatuadoresDTO desde(TatuadoresEntity e) {
		return new TatuadoresDTO(e.getIdTatuadores(), e.getNombre(), e.getApellidos(), e.getEmail(),
				e.getEspecialidad(), e.getDescripcion(), e.getActivo());
	}
}
