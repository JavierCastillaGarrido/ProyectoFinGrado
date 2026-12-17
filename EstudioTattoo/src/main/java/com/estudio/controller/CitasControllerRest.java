package com.estudio.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.dtos.CitasDTO;
import com.estudio.dtos.request.CitaRequest;
import com.estudio.seguridad.UsuarioActual;
import com.estudio.servicio.ICitasService;

import jakarta.validation.Valid;

/** Requiere autenticación. Un CLIENTE solo ve y modifica sus citas; un ADMIN, todas. */
@RestController
@RequestMapping("/citas")
public class CitasControllerRest {

	private final ICitasService citasService;

	public CitasControllerRest(ICitasService citasService) {
		this.citasService = citasService;
	}

	/** Filtros opcionales. Para un CLIENTE el filtro de cliente se fuerza a él mismo. */
	@GetMapping
	public List<CitasDTO> buscar(
			@RequestParam(required = false) Integer idCitas,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam(required = false) Integer cliente,
			@RequestParam(required = false) Integer tatuador,
			@RequestParam(required = false) Integer tatuaje,
			@RequestParam(required = false) Boolean activo,
			Authentication auth) {
		return citasService.buscar(idCitas, fecha, cliente, tatuador, tatuaje, activo, UsuarioActual.de(auth));
	}

	/** Días con alguna cita activa del tatuador indicado (o de todos), sin datos personales. */
	@GetMapping("/ocupadas")
	public List<LocalDate> fechasOcupadas(@RequestParam(required = false) Integer tatuador) {
		return citasService.fechasOcupadas(tatuador);
	}

	@GetMapping("/{id}")
	public CitasDTO obtener(@PathVariable Integer id, Authentication auth) {
		return citasService.obtener(id, UsuarioActual.de(auth));
	}

	@PostMapping
	public ResponseEntity<CitasDTO> crear(@Valid @RequestBody CitaRequest datos, Authentication auth) {
		CitasDTO creada = citasService.crear(datos, UsuarioActual.de(auth));
		return ResponseEntity.created(URI.create("/citas/" + creada.idCitas())).body(creada);
	}

	@PutMapping
	public CitasDTO actualizar(@Valid @RequestBody CitaRequest datos, Authentication auth) {
		return citasService.actualizar(datos, UsuarioActual.de(auth));
	}

	/** Cancelación (baja lógica: activo = false). */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> cancelar(@PathVariable Integer id, Authentication auth) {
		citasService.cancelar(id, UsuarioActual.de(auth));
		return ResponseEntity.noContent().build();
	}
}
