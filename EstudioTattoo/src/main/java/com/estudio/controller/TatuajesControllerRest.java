package com.estudio.controller;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.estudio.dtos.ColorTamanoDTO;
import com.estudio.dtos.TatuajesDTO;
import com.estudio.dtos.request.TatuajeRequest;
import com.estudio.negocio.ITatuajesService;
import com.estudio.repositories.ICitasRepository;
import com.estudio.repositories.ITatuajesRepository;
import com.estudio.seguridad.UsuarioActual;

import jakarta.validation.Valid;

/**
 * Lectura y cálculo de precio públicos. Crear un tatuaje requiere estar
 * autenticado (se diseña al pedir cita); editarlo, ser ADMIN o tenerlo en una
 * cita propia.
 */
@RestController
public class TatuajesControllerRest {

	@Autowired
	private ITatuajesRepository tatuajesRepository;

	@Autowired
	private ICitasRepository citasRepository;
	
	@Autowired
	ITatuajesService tatuajesService;
	
	/********************************* LISTAR TATUAJES ******************************************/
	
	@GetMapping(value = "/tatuajes", params = {"idTatuajes", "descripcion", "color", "tamano", "precio"})
	public List<TatuajesDTO> obtenerTatuajesConFiltros(
			@RequestParam (value="idTatuajes",required=false)Integer idTatuajes,
			@RequestParam (value="descripcion",required=false)String descripcion,
			@RequestParam (value="color",required=false)String color,
			@RequestParam (value="tamano",required=false)double tamano,
			@RequestParam (value="precio",required=false)double precio) {
		
		if ("".equals(descripcion)) descripcion = null;
        if ("".equals(color)) color = null;
		
		List<TatuajesDTO> tatu = tatuajesRepository.buscarTatuajes(idTatuajes, descripcion, color, tamano, precio);
		
		return tatu;
	}
	
	@GetMapping(value="/tatuajes/{idTatuajes}")
	public ResponseEntity<TatuajesDTO> obtenerTatuajesPorId(@PathVariable("idTatuajes")Integer idTatuajes){
		
		TatuajesDTO tatu = TatuajesDTO.desde(tatuajesRepository.findById(idTatuajes).get());
		
		return new ResponseEntity<>(tatu, HttpStatus.OK);
		
	}
	
	@GetMapping(value="/tatuajes")
	public List<TatuajesDTO> obtenerTodosTatuajes(){
		
		return StreamSupport.stream(tatuajesRepository.findAll().spliterator(), false)
				.map(TatuajesDTO::desde)
				.toList();
		
	}
	
	/********************************* INSERTAR TATUAJES ******************************************/

	@PostMapping("/tatuajes")
	public ResponseEntity<String> insertarTatuaje(@Valid @RequestBody TatuajeRequest tatuajes)
			throws ClassNotFoundException, SQLException {
		
		// El precio lo recalcula el servicio a partir de color y tamaño.
		Integer resul = tatuajesService.insertarTatuajes(tatuajes.descripcion(), tatuajes.color().toString(),
				tatuajes.tamano(), 0);
		
		if (resul != null && resul >=1) {			
			return new ResponseEntity<>("Tatuaje insertado correctamente", HttpStatus.CREATED);
		}else {
			return new ResponseEntity<>("Tatuaje no se inserto correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}
	
	/********************************* ACTUALIZAR TATUAJES ******************************************/

	@PutMapping("/tatuajes")
	public ResponseEntity<String> actualizarTatuaje(@Valid @RequestBody TatuajeRequest tatuajes, Authentication auth)
			throws ClassNotFoundException, SQLException {
		
		if (tatuajes.idTatuajes() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del tatuaje es obligatorio");
		}
		if (!tatuajesRepository.existsById(tatuajes.idTatuajes())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tatuaje no encontrado");
		}
		if (!UsuarioActual.esAdmin(auth) && !esTatuajeExclusivoDe(tatuajes.idTatuajes(), UsuarioActual.id(auth))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso sobre este tatuaje");
		}
		
		Integer resul = tatuajesService.actualizarTatuajes(tatuajes.idTatuajes(), tatuajes.descripcion(),
				tatuajes.color().toString(), tatuajes.tamano(), 0);

		if (resul != null && resul >=1) {			
			return new ResponseEntity<>("Tatuaje actualizado correctamente", HttpStatus.OK);
		}else {
			return new ResponseEntity<>("Tatuaje no se actualizado correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Un cliente solo puede editar un tatuaje si lo usa en alguna cita suya y
	 * NINGÚN otro cliente lo usa. Así, reservar un tatuaje compartido o del
	 * catálogo no da derecho a modificarlo para los demás.
	 */
	private boolean esTatuajeExclusivoDe(Integer idTatuaje, Integer idCliente) {
		return citasRepository.existsByTatuajes_IdTatuajesAndCliente_IdClientes(idTatuaje, idCliente)
				&& !citasRepository.existsByTatuajes_IdTatuajesAndCliente_IdClientesNot(idTatuaje, idCliente);
	}

	/********************************* 	CALCULAR PRECIO ******************************************/
	
	@PostMapping("/tatuajes/calcularPrecio")
	public Double calcularPrecio(@Valid @RequestBody ColorTamanoDTO colorTamano) {
		
        return tatuajesService.calcularPrecio(colorTamano.getColor(), colorTamano.getTamano());
        
	}
	
}
