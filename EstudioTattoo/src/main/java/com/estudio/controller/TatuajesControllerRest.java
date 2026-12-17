package com.estudio.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.dtos.TatuajesDTO;
import com.estudio.dtos.request.CalculoPrecioRequest;
import com.estudio.dtos.request.TatuajeRequest;
import com.estudio.seguridad.UsuarioActual;
import com.estudio.servicio.ITatuajesService;

import jakarta.validation.Valid;

/**
 * Lectura y cálculo de precio públicos. Crear requiere estar autenticado (el
 * cliente queda como creador del diseño); editar, ser ADMIN o el creador.
 */
@RestController
@RequestMapping("/tatuajes")
public class TatuajesControllerRest {

	private final ITatuajesService tatuajesService;

	public TatuajesControllerRest(ITatuajesService tatuajesService) {
		this.tatuajesService = tatuajesService;
	}

	/** Filtros opcionales; "tamano" y "precio" son valores mínimos. */
	@GetMapping
	public List<TatuajesDTO> buscar(
			@RequestParam(required = false) Integer idTatuajes,
			@RequestParam(required = false) String descripcion,
			@RequestParam(required = false) Integer color,
			@RequestParam(required = false) Double tamano,
			@RequestParam(required = false) Double precio) {
		return tatuajesService.buscar(idTatuajes, descripcion, color, tamano, precio);
	}

	@GetMapping("/{id}")
	public TatuajesDTO obtener(@PathVariable Integer id) {
		return tatuajesService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<TatuajesDTO> crear(@Valid @RequestBody TatuajeRequest datos, Authentication auth) {
		TatuajesDTO creado = tatuajesService.crear(datos, UsuarioActual.de(auth));
		return ResponseEntity.created(URI.create("/tatuajes/" + creado.idTatuajes())).body(creado);
	}

	@PutMapping
	public TatuajesDTO actualizar(@Valid @RequestBody TatuajeRequest datos, Authentication auth) {
		return tatuajesService.actualizar(datos, UsuarioActual.de(auth));
	}

	@PostMapping("/calcularPrecio")
	public double calcularPrecio(@Valid @RequestBody CalculoPrecioRequest datos) {
		return tatuajesService.calcularPrecio(datos.color(), datos.tamano());
	}
}
