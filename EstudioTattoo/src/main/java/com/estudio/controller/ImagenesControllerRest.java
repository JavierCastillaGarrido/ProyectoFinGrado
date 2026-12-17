package com.estudio.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.dtos.ImagenesDTO;
import com.estudio.servicio.IImagenesService;

/** Galería pública de trabajos. */
@RestController
@RequestMapping("/imagenes")
public class ImagenesControllerRest {

	private final IImagenesService imagenesService;

	public ImagenesControllerRest(IImagenesService imagenesService) {
		this.imagenesService = imagenesService;
	}

	/** Filtros opcionales. */
	@GetMapping
	public List<ImagenesDTO> buscar(
			@RequestParam(required = false) Integer idImagen,
			@RequestParam(required = false) Integer tatuador,
			@RequestParam(required = false) String descripcion) {
		return imagenesService.buscar(idImagen, tatuador, descripcion);
	}

	@GetMapping("/{id}")
	public ImagenesDTO obtener(@PathVariable Integer id) {
		return imagenesService.obtener(id);
	}
}
