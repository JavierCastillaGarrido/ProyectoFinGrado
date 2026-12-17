package com.estudio.servicio.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estudio.dtos.TatuadoresDTO;
import com.estudio.dtos.request.TatuadorRequest;
import com.estudio.entities.TatuadoresEntity;
import com.estudio.excepciones.ConflictoException;
import com.estudio.excepciones.PeticionInvalidaException;
import com.estudio.excepciones.RecursoNoEncontradoException;
import com.estudio.repositories.ITatuadoresRepository;
import com.estudio.servicio.ITatuadoresService;
import com.estudio.utils.Textos;

@Service
@Transactional(readOnly = true)
public class TatuadoresService implements ITatuadoresService {

	private final ITatuadoresRepository tatuadoresRepository;

	public TatuadoresService(ITatuadoresRepository tatuadoresRepository) {
		this.tatuadoresRepository = tatuadoresRepository;
	}

	@Override
	public List<TatuadoresDTO> buscar(Integer id, String nombre, String apellidos, String email,
			String especialidad, String descripcion, Boolean activo) {
		return tatuadoresRepository.buscar(id, Textos.vacioANull(nombre), Textos.vacioANull(apellidos),
				Textos.vacioANull(email), Textos.vacioANull(especialidad), Textos.vacioANull(descripcion), activo)
				.stream().map(TatuadoresDTO::desde).toList();
	}

	@Override
	public TatuadoresDTO obtener(Integer id) {
		return TatuadoresDTO.desde(buscarEntidad(id));
	}

	@Override
	@Transactional
	public TatuadoresDTO crear(TatuadorRequest datos) {
		String email = datos.email().trim().toLowerCase();
		if (tatuadoresRepository.existsByEmail(email)) {
			throw new ConflictoException("Ya existe un tatuador con ese email");
		}
		TatuadoresEntity tatuador = new TatuadoresEntity();
		copiar(datos, email, tatuador);
		return TatuadoresDTO.desde(tatuadoresRepository.save(tatuador));
	}

	@Override
	@Transactional
	public TatuadoresDTO actualizar(TatuadorRequest datos) {
		if (datos.idTatuadores() == null) {
			throw new PeticionInvalidaException("El id del tatuador es obligatorio");
		}
		TatuadoresEntity tatuador = buscarEntidad(datos.idTatuadores());
		String email = datos.email().trim().toLowerCase();
		if (tatuadoresRepository.existsByEmailAndIdTatuadoresNot(email, tatuador.getIdTatuadores())) {
			throw new ConflictoException("Ya existe un tatuador con ese email");
		}
		copiar(datos, email, tatuador);
		return TatuadoresDTO.desde(tatuador);
	}

	@Override
	@Transactional
	public void desactivar(Integer id) {
		buscarEntidad(id).setActivo(false);
	}

	private TatuadoresEntity buscarEntidad(Integer id) {
		return tatuadoresRepository.findById(id)
				.orElseThrow(() -> RecursoNoEncontradoException.de("Tatuador", id));
	}

	private static void copiar(TatuadorRequest datos, String email, TatuadoresEntity destino) {
		destino.setNombre(datos.nombre().trim());
		destino.setApellidos(datos.apellidos().trim());
		destino.setEmail(email);
		destino.setEspecialidad(Textos.vacioANull(datos.especialidad()));
		destino.setDescripcion(Textos.vacioANull(datos.descripcion()));
		destino.setActivo(datos.activoOPorDefecto());
	}
}
