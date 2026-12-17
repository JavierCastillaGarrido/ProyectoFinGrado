package com.estudio.servicio.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estudio.dtos.CitasDTO;
import com.estudio.dtos.request.CitaRequest;
import com.estudio.entities.CitasEntity;
import com.estudio.entities.ClientesEntity;
import com.estudio.entities.TatuadoresEntity;
import com.estudio.entities.TatuajesEntity;
import com.estudio.excepciones.AccesoDenegadoException;
import com.estudio.excepciones.ConflictoException;
import com.estudio.excepciones.PeticionInvalidaException;
import com.estudio.excepciones.RecursoNoEncontradoException;
import com.estudio.repositories.ICitasRepository;
import com.estudio.repositories.IClientesRepository;
import com.estudio.repositories.ITatuadoresRepository;
import com.estudio.repositories.ITatuajesRepository;
import com.estudio.seguridad.UsuarioAutenticado;
import com.estudio.servicio.ICitasService;

@Service
@Transactional(readOnly = true)
public class CitasService implements ICitasService {

	private final ICitasRepository citasRepository;
	private final IClientesRepository clientesRepository;
	private final ITatuadoresRepository tatuadoresRepository;
	private final ITatuajesRepository tatuajesRepository;

	public CitasService(ICitasRepository citasRepository, IClientesRepository clientesRepository,
			ITatuadoresRepository tatuadoresRepository, ITatuajesRepository tatuajesRepository) {
		this.citasRepository = citasRepository;
		this.clientesRepository = clientesRepository;
		this.tatuadoresRepository = tatuadoresRepository;
		this.tatuajesRepository = tatuajesRepository;
	}

	@Override
	public List<CitasDTO> buscar(Integer id, LocalDate fecha, Integer cliente, Integer tatuador, Integer tatuaje,
			Boolean activo, UsuarioAutenticado usuario) {
		Integer filtroCliente = usuario.admin() ? cliente : usuario.id();
		return citasRepository.buscar(id, fecha, filtroCliente, tatuador, tatuaje, activo)
				.stream().map(CitasDTO::desde).toList();
	}

	@Override
	public List<LocalDate> fechasOcupadas(Integer tatuador) {
		return citasRepository.buscarFechasOcupadas(tatuador);
	}

	@Override
	public CitasDTO obtener(Integer id, UsuarioAutenticado usuario) {
		return CitasDTO.desde(buscarCitaPropia(id, usuario));
	}

	@Override
	@Transactional
	public CitasDTO crear(CitaRequest datos, UsuarioAutenticado usuario) {
		CitasEntity cita = new CitasEntity();
		aplicar(datos, cita, usuario);
		return CitasDTO.desde(citasRepository.save(cita));
	}

	@Override
	@Transactional
	public CitasDTO actualizar(CitaRequest datos, UsuarioAutenticado usuario) {
		if (datos.idCitas() == null) {
			throw new PeticionInvalidaException("El id de la cita es obligatorio");
		}
		CitasEntity cita = buscarCitaPropia(datos.idCitas(), usuario);
		aplicar(datos, cita, usuario);
		return CitasDTO.desde(cita);
	}

	@Override
	@Transactional
	public void cancelar(Integer id, UsuarioAutenticado usuario) {
		buscarCitaPropia(id, usuario).setActivo(false);
	}

	// ------------------------------------------------------------------

	/** 404 si no existe; 403 si no es suya y no es ADMIN. */
	private CitasEntity buscarCitaPropia(Integer id, UsuarioAutenticado usuario) {
		CitasEntity cita = citasRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("Cita", id));
		if (!usuario.puedeVerDatosDe(cita.getCliente().getIdClientes())) {
			throw new AccesoDenegadoException("No puedes acceder a citas de otro cliente");
		}
		return cita;
	}

	private void aplicar(CitaRequest datos, CitasEntity cita, UsuarioAutenticado usuario) {
		boolean activa = datos.activoOPorDefecto();
		if (activa && citasRepository.contarCitasActivasDelTatuadorEnFecha(datos.fecha(), datos.idTatuador(),
				cita.getIdCitas()) > 0) {
			throw new ConflictoException("El tatuador ya tiene una cita el " + datos.fecha());
		}

		cita.setFecha(datos.fecha());
		cita.setActivo(activa);
		cita.setCliente(resolverCliente(datos, usuario));
		cita.setTatuador(resolverTatuador(datos.idTatuador()));
		cita.setTatuajes(resolverTatuaje(datos.idTatuaje(), usuario));
	}

	/** Un CLIENTE siempre reserva para sí mismo; un ADMIN debe indicar el cliente. */
	private ClientesEntity resolverCliente(CitaRequest datos, UsuarioAutenticado usuario) {
		Integer idCliente = usuario.admin() ? datos.idCliente() : usuario.id();
		if (idCliente == null) {
			throw new PeticionInvalidaException("El cliente es obligatorio");
		}
		return clientesRepository.findById(idCliente)
				.orElseThrow(() -> RecursoNoEncontradoException.de("Cliente", idCliente));
	}

	private TatuadoresEntity resolverTatuador(Integer idTatuador) {
		TatuadoresEntity tatuador = tatuadoresRepository.findById(idTatuador)
				.orElseThrow(() -> RecursoNoEncontradoException.de("Tatuador", idTatuador));
		if (!Boolean.TRUE.equals(tatuador.getActivo())) {
			throw new PeticionInvalidaException("El tatuador seleccionado no está activo");
		}
		return tatuador;
	}

	/** Un CLIENTE solo puede reservar tatuajes del catálogo o diseños propios. */
	private TatuajesEntity resolverTatuaje(Integer idTatuaje, UsuarioAutenticado usuario) {
		TatuajesEntity tatuaje = tatuajesRepository.findById(idTatuaje)
				.orElseThrow(() -> RecursoNoEncontradoException.de("Tatuaje", idTatuaje));
		ClientesEntity creador = tatuaje.getCreador();
		if (!usuario.admin() && creador != null && !usuario.id().equals(creador.getIdClientes())) {
			throw new AccesoDenegadoException("No puedes reservar un diseño de otro cliente");
		}
		return tatuaje;
	}
}
