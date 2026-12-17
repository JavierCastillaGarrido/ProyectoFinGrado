package com.estudio.controller;

import java.net.URI;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.request.ClienteActualizarRequest;
import com.estudio.dtos.request.ClienteRegistroRequest;
import com.estudio.negocio.IClientesService;
import com.estudio.repositories.IClientesRepository;
import com.estudio.seguridad.UsuarioActual;

import jakarta.validation.Valid;

@RestController
public class ClientesControllerRest {

	@Autowired
	private IClientesRepository clientesRepository;
	
	@Autowired
	IClientesService clientesService;
	
	/********************************* LISTAR CLIENTES (ADMIN) ******************************************/

	 @GetMapping(value = "/clientes", params = {"id", "nombre", "apellidos", "telefono", "email"})
	    public List<ClientesDTO> obtenerClientesConFiltros(
	            @RequestParam(value = "id", required = false) Integer id,
	            @RequestParam(value = "nombre", required = false) String nombre,
	            @RequestParam(value = "apellidos", required = false) String apellidos,
	            @RequestParam(value = "telefono", required = false) String telefono,
	            @RequestParam(value = "email", required = false) String email) {

	        if ("".equals(nombre)) nombre = null;
	        if ("".equals(apellidos)) apellidos = null;
	        if ("".equals(telefono)) telefono = null;
	        if ("".equals(email)) email = null;

	        return clientesRepository.buscarClientes(id, nombre, apellidos, telefono, email);
	    }
	
	@GetMapping("/clientes")
	public List<ClientesDTO> obtenerTodosClientes() {
		
		return StreamSupport.stream(clientesRepository.findAll().spliterator(), false)
				.map(ClientesDTO::desde)
				.toList();
		
	}

	/********************************* PERFIL (PROPIO O ADMIN) ******************************************/
	
	@GetMapping(value="/clientes/{idClientes}")
	public ResponseEntity<ClientesDTO> obtenerClientesPorId(@PathVariable("idClientes")Integer idClientes,
			Authentication auth){
		
		UsuarioActual.exigirPropietarioOAdmin(auth, idClientes);
		ClientesDTO cliente = ClientesDTO.desde(clientesRepository.findById(idClientes).get());
		
		return ResponseEntity.ok(cliente);
		
	}
	
	/********************************* REGISTRO (PÚBLICO) ******************************************/

	@PostMapping("/clientes")
	public ResponseEntity<ClientesDTO> insertarClientes (@Valid @RequestBody ClienteRegistroRequest clientes)
			throws ClassNotFoundException, SQLException {
		
		Integer id = clientesService.insertarClientes(clientes);
		ClientesDTO creado = ClientesDTO.desde(clientesRepository.findById(id).get());
		
		return ResponseEntity.created(URI.create("/clientes/" + id)).body(creado);
	}
	
	/********************************* ACTUALIZAR CLIENTES (PROPIO O ADMIN) ******************************************/

	@PutMapping("/clientes")
	public ResponseEntity<ClientesDTO> actualizarClientes (@Valid @RequestBody ClienteActualizarRequest clientes,
			Authentication auth) throws ClassNotFoundException, SQLException {
		
		UsuarioActual.exigirPropietarioOAdmin(auth, clientes.idClientes());
		
		return ResponseEntity.ok(clientesService.actualizarClientes(clientes));
	}

}
