package com.estudio.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.dtos.TatuadoresDTO;
import com.estudio.dtos.request.TatuadorRequest;
import com.estudio.servicio.ITatuadoresService;

import jakarta.validation.Valid;

/** Lectura pública; alta, edición y baja solo para ADMIN (SecurityConfig). */
@RestController
@RequestMapping("/tatuadores")
public class TatuadoresControllerRest {

	private final ITatuadoresService tatuadoresService;

	public TatuadoresControllerRest(ITatuadoresService tatuadoresService) {
		this.tatuadoresService = tatuadoresService;
	}

	/** Todos los filtros son opcionales; sin filtros devuelve todos los tatuadores. */
	@GetMapping
	public List<TatuadoresDTO> buscar(
			@RequestParam(required = false) Integer idTatuadores,
			@RequestParam(required = false) String nombre,
			@RequestParam(required = false) String apellidos,
			@RequestParam(required = false) String email,
			@RequestParam(required = false) String especialidad,
			@RequestParam(required = false) String descripcion,
			@RequestParam(required = false) Boolean activo) {
		return tatuadoresService.buscar(idTatuadores, nombre, apellidos, email, especialidad, descripcion, activo);
	}

	@GetMapping("/{id}")
	public TatuadoresDTO obtener(@PathVariable Integer id) {
		return tatuadoresService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<TatuadoresDTO> crear(@Valid @RequestBody TatuadorRequest datos) {
		TatuadoresDTO creado = tatuadoresService.crear(datos);
		return ResponseEntity.created(URI.create("/tatuadores/" + creado.idTatuadores())).body(creado);
	}

	@PutMapping
	public TatuadoresDTO actualizar(@Valid @RequestBody TatuadorRequest datos) {
		return tatuadoresService.actualizar(datos);
	}

	/** Baja lógica (activo = false). */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> desactivar(@PathVariable Integer id) {
		tatuadoresService.desactivar(id);
		return ResponseEntity.noContent().build();
	}
}
