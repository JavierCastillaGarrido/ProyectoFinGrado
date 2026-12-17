package com.estudio.dtos;

import com.estudio.entities.TatuajesEntity;

/** idCreador es null en los tatuajes del catálogo del estudio. */
public record TatuajesDTO(
		Integer idTatuajes,
		String descripcion,
		Integer color,
		Double tamano,
		Double precio,
		Integer idCreador) {

	public static TatuajesDTO desde(TatuajesEntity e) {
		Integer creador = e.getCreador() == null ? null : e.getCreador().getIdClientes();
		return new TatuajesDTO(e.getIdTatuajes(), e.getDescripcion(), e.getColor(), e.getTamano(), e.getPrecio(),
				creador);
	}
}
