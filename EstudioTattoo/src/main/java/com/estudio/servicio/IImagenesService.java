package com.estudio.servicio;

import java.util.List;

import com.estudio.dtos.ImagenesDTO;

public interface IImagenesService {

	List<ImagenesDTO> buscar(Integer id, Integer tatuador, String descripcion);

	ImagenesDTO obtener(Integer id);
}
