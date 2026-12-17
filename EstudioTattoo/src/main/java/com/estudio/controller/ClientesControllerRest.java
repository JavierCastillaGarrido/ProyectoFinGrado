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

import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.request.ClienteActualizarRequest;
import com.estudio.dtos.request.ClienteRegistroRequest;
import com.estudio.seguridad.UsuarioActual;
import com.estudio.servicio.IClientesService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/clientes")
public class ClientesControllerRest {

	private final IClientesService clientesService;

	public ClientesControllerRest(IClientesService clientesService) {
		this.clientesService = clientesService;
	}

	/** Listado con filtros opcionales. Solo ADMIN (SecurityConfig). */
	@GetMapping
	public List<ClientesDTO> buscar(
			@RequestParam(required = false) Integer id,
			@RequestParam(required = false) String nombre,
			@RequestParam(required = false) String apellidos,
			@RequestParam(required = false) String telefono,
			@RequestParam(required = false) String email) {
		return clientesService.buscar(id, nombre, apellidos, telefono, email);
	}

	/** Perfil: el propio cliente o un ADMIN. */
	@GetMapping("/{id}")
	public ClientesDTO obtener(@PathVariable Integer id, Authentication auth) {
		return clientesService.obtener(id, UsuarioActual.de(auth));
	}

	/** Registro público. */
	@PostMapping
	public ResponseEntity<ClientesDTO> registrar(@Valid @RequestBody ClienteRegistroRequest datos) {
		ClientesDTO creado = clientesService.registrar(datos);
		return ResponseEntity.created(URI.create("/clientes/" + creado.idClientes())).body(creado);
	}

	/** Edición: el propio cliente o un ADMIN. */
	@PutMapping
	public ClientesDTO actualizar(@Valid @RequestBody ClienteActualizarRequest datos, Authentication auth) {
		return clientesService.actualizar(datos, UsuarioActual.de(auth));
	}
}
