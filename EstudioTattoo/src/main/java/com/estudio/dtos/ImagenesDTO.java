package com.estudio.dtos;

import com.estudio.entities.ImagenesEntity;

public record ImagenesDTO(
		Integer idImagen,
		Integer idTatuador,
		String descripcion,
		String imagenes) {

	public static ImagenesDTO desde(ImagenesEntity e) {
		return new ImagenesDTO(e.getIdImagen(), e.getTatuador().getIdTatuadores(), e.getDescripcion(),
				e.getImagenes());
	}
}
