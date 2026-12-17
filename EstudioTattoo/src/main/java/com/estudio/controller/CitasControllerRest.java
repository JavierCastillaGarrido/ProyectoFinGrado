package com.estudio.controller;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.estudio.dtos.CitasDTO;
import com.estudio.dtos.request.CitaRequest;
import com.estudio.entities.CitasEntity;
import com.estudio.negocio.ICitasService;
import com.estudio.repositories.ICitasRepository;
import com.estudio.seguridad.UsuarioActual;

import jakarta.validation.Valid;

/**
 * Citas: requieren usuario autenticado. Un CLIENTE solo ve y modifica sus
 * propias citas; un ADMIN gestiona todas.
 */
@RestController
public class CitasControllerRest {

	@Autowired
	private ICitasRepository citasRepository;
	
	@Autowired
	ICitasService citasService;
	
	/********************************* LISTAR CITAS ******************************************/
	
	@GetMapping("/citas")
	public List<CitasDTO> obtenerTodosCitas(Authentication auth) throws ClassNotFoundException, SQLException {
		
		if (UsuarioActual.esAdmin(auth)) {
			return StreamSupport.stream(citasRepository.findAll().spliterator(), false)
					.map(CitasDTO::desde)
					.toList();
		}
		return citasService.buscarCitas(null, null, UsuarioActual.id(auth), null, null, null);
		
	}

	@GetMapping(value="/citas", params = {"idCitas","fecha","cliente","tatuador","tatuajes","activo"})
	public List<CitasDTO> obtenerCitasConFiltros(
			@RequestParam (value="idCitas",required=false) Integer idCitas,
			@RequestParam (value="fecha",required=false)String fecha,
			@RequestParam (value="cliente",required=false)Integer cliente,
			@RequestParam (value="tatuador",required=false)Integer tatuador,
			@RequestParam (value="tatuajes",required=false)Integer tatuajes,
			@RequestParam (value="activo",required=false)Integer activo,
			Authentication auth) throws ClassNotFoundException, SQLException{
		
		if (!UsuarioActual.esAdmin(auth)) {
			cliente = UsuarioActual.id(auth); // un cliente solo puede consultar sus citas
		}
		return citasService.buscarCitas(idCitas, fecha, cliente, tatuador, tatuajes, activo);
		
	}

	/** Fechas ya reservadas (citas activas), sin datos personales. */
	@GetMapping("/citas/ocupadas")
	public List<String> obtenerFechasOcupadas() {
		return citasRepository.buscarFechasOcupadas();
	}
	
	@GetMapping(value="/citas/{idCitas}")
	public ResponseEntity<CitasDTO> obtenerCitasPorId(@PathVariable("idCitas")Integer idCitas, Authentication auth){
		
		CitasEntity cita = buscarCitaPropia(idCitas, auth);
		
		return ResponseEntity.ok(CitasDTO.desde(cita));
		
	}
	
	/********************************* INSERTAR CITAS ******************************************/

	@PostMapping("/citas")
	public ResponseEntity<String> insertarCitas (@Valid @RequestBody CitaRequest citas, Authentication auth)
			throws ClassNotFoundException, SQLException {
		
		Integer idCliente = clienteDeLaCita(citas, auth);
		Integer resul = citasService.insertarCitas(citas.fecha().toString(), idCliente, citas.idTatuador(),
				citas.idTatuaje(), citas.activoOPorDefecto());
		
		if (resul != null && resul >=1) {			
			return new ResponseEntity<>("Cita insertada correctamente", HttpStatus.CREATED);
		}else {
			return new ResponseEntity<>("Cita no se inserto correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/********************************* ACTUALIZAR CITAS ******************************************/

	@PutMapping("/citas")
	public ResponseEntity<String> actualizarCitas (@Valid @RequestBody CitaRequest citas, Authentication auth)
			throws ClassNotFoundException, SQLException {
		
		if (citas.idCitas() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id de la cita es obligatorio");
		}
		buscarCitaPropia(citas.idCitas(), auth);
		Integer idCliente = clienteDeLaCita(citas, auth);
		
		Integer resul = citasService.actualizarCitas(citas.idCitas(), citas.fecha().toString(), idCliente,
				citas.idTatuador(), citas.idTatuaje(), citas.activoOPorDefecto());
		
		if (resul != null && resul >=1) {			
			return new ResponseEntity<>("Cita actualizada correctamente", HttpStatus.OK);
		}else {
			return new ResponseEntity<>("Cita no se actualizo correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/********************************* BORRAR (CANCELAR) CITAS ******************************************/
	
	@DeleteMapping("/citas/{id}")
	public ResponseEntity<String> borrarCitas(@PathVariable("id") Integer id, Authentication auth)
			throws ClassNotFoundException, SQLException {
		
		buscarCitaPropia(id, auth);
		Integer resultado = citasService.borrarCitas(id);
		
		if (resultado != null && resultado >=1) {			
			return new ResponseEntity<>("Cita borrada correctamente", HttpStatus.OK);
		}else {
			return new ResponseEntity<>("Cita no se borro correctamente", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/********************************* AUXILIARES ******************************************/

	/** Devuelve la cita si existe (404) y pertenece al usuario o este es ADMIN (403). */
	private CitasEntity buscarCitaPropia(Integer idCitas, Authentication auth) {
		CitasEntity cita = citasRepository.findById(idCitas)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
		UsuarioActual.exigirPropietarioOAdmin(auth, cita.getCliente().getIdClientes());
		return cita;
	}

	/** Un CLIENTE siempre reserva para sí mismo; un ADMIN debe indicar el cliente. */
	private Integer clienteDeLaCita(CitaRequest citas, Authentication auth) {
		if (!UsuarioActual.esAdmin(auth)) {
			return UsuarioActual.id(auth);
		}
		if (citas.idCliente() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente es obligatorio");
		}
		return citas.idCliente();
	}

}
