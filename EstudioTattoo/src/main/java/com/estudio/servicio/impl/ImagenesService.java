package com.estudio.servicio.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estudio.dtos.ImagenesDTO;
import com.estudio.excepciones.RecursoNoEncontradoException;
import com.estudio.repositories.IImagenesRepository;
import com.estudio.servicio.IImagenesService;
import com.estudio.utils.Textos;

@Service
@Transactional(readOnly = true)
public class ImagenesService implements IImagenesService {

	private final IImagenesRepository imagenesRepository;

	public ImagenesService(IImagenesRepository imagenesRepository) {
		this.imagenesRepository = imagenesRepository;
	}

	@Override
	public List<ImagenesDTO> buscar(Integer id, Integer tatuador, String descripcion) {
		return imagenesRepository.buscar(id, tatuador, Textos.vacioANull(descripcion))
				.stream().map(ImagenesDTO::desde).toList();
	}

	@Override
	public ImagenesDTO obtener(Integer id) {
		return imagenesRepository.findById(id).map(ImagenesDTO::desde)
				.orElseThrow(() -> RecursoNoEncontradoException.de("Imagen", id));
	}
}
