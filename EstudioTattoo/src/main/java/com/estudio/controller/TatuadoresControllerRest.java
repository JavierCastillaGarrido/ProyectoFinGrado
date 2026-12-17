package com.estudio.controller;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.estudio.dtos.TatuadoresDTO;
import com.estudio.dtos.request.TatuadorRequest;
import com.estudio.negocio.ITatuadoresService;
import com.estudio.repositories.ITatuadoresRepository;

import jakarta.validation.Valid;

/** Lectura pública; alta, edición y baja solo para ADMIN (ver SecurityConfig). */
@RestController
public class TatuadoresControllerRest {

	@Autowired
	private ITatuadoresRepository tatuadoresRepository;
	
	@Autowired
	ITatuadoresService tatuadoresService;
	
	/********************************* LISTAR TATUADORES ******************************************/

	@GetMapping(value="/tatuadores", params = {"idTatuadores","nombre","apellidos","email","especialidad","descripcion","activo"})
	public List<TatuadoresDTO> obtenerTatuadoresConFiltros(
			@RequestParam (value="idTatuajes",required=false) Integer idTatuadores,
			@RequestParam (value="nombre",required=false)String nombre,
			@RequestParam (value="apellidos",required=false)String apellidos,
			@RequestParam (value="email",required=false)String email,
			@RequestParam (value="especialidad",required=false)String especialidad,
			@RequestParam (value="descripcion",required=false)String descripcion,
			@RequestParam (value="activo",required=false)Integer activo){
		
		if ("".equals(nombre)) nombre = null;
        if ("".equals(apellidos)) apellidos = null;
        if ("".equals(email)) email = null;
        if ("".equals(especialidad)) especialidad = null;
        if ("".equals(descripcion)) descripcion = null;
		
		
		List<TatuadoresDTO> tatuado = tatuadoresRepository.buscarTatuadores(idTatuadores, nombre, apellidos, email, especialidad, descripcion, activo);
		
		return tatuado;
		
	}
	
	@GetMapping(value="/tatuadores/{idTatuadores}")
	public ResponseEntity<TatuadoresDTO> obtenerTatuadoresPorId(@PathVariable("idTatuadores")Integer idTatuadores){
		
		TatuadoresDTO tatuado = TatuadoresDTO.desde(tatuadoresRepository.findById(idTatuadores).get());
		
		return new ResponseEntity<>(tatuado, HttpStatus.OK);
		
	}
	
	@GetMapping("/tatuadores")
	public List<TatuadoresDTO> obtenerTodosTatuadores() {
		
		return StreamSupport.stream(tatuadoresRepository.findAll().spliterator(), false)
				.map(TatuadoresDTO::desde)
				.toList();
		
	}
	
	/********************************* INSERTAR TATUADORES ******************************************/

	@PostMapping("/tatuadores")
	public ResponseEntity<String> insertarTatuadores (@Valid @RequestBody TatuadorRequest tatuadores)
			throws ClassNotFoundException, SQLException {
		
		Integer resul = tatuadoresService.insertarTatuador(tatuadores.nombre(), tatuadores.apellidos(),
				tatuadores.email(), tatuadores.especialidad(), tatuadores.descripcion(), tatuadores.activoOPorDefecto());
		
		if (resul != null && resul >=1) {			
			return new ResponseEntity<>("Tatuador insertado correctamente", HttpStatus.CREATED);
		}else {
			return new ResponseEntity<>("Tatuador no se insertado correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/********************************* ACTUALIZAR TATUADORES ******************************************/

	@PutMapping("/tatuadores")
	public ResponseEntity<String> actualizarTatuadores (@Valid @RequestBody TatuadorRequest tatuadores)
			throws ClassNotFoundException, SQLException {
		
		if (tatuadores.idTatuadores() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del tatuador es obligatorio");
		}
		Integer resul = tatuadoresService.actualizarTatudor(tatuadores.idTatuadores(), tatuadores.nombre(),
				tatuadores.apellidos(), tatuadores.email(), tatuadores.especialidad(), tatuadores.descripcion(),
				tatuadores.activoOPorDefecto());
		
		if (resul != null && resul >=1) {			
			return new ResponseEntity<>("Tatuador actualizado correctamente", HttpStatus.OK);
		}else {
			return new ResponseEntity<>("Tatuador no se actualizado correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/********************************* BORRAR TATUADORES ******************************************/
	
	@DeleteMapping("/tatuadores/{id}")
	public ResponseEntity<String> borrarTatuadores(@PathVariable("id") Integer id) throws ClassNotFoundException, SQLException {
		
		Integer resultado = tatuadoresService.borrarTatuador(id);
		
		if (resultado != null && resultado >=1) {			
			return new ResponseEntity<>("Tatuador borrado correctamente", HttpStatus.OK);
		}else {
			return new ResponseEntity<>("Tatuador no se borrado correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
}
