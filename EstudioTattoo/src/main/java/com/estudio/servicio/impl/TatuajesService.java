package com.estudio.servicio.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estudio.dtos.TatuajesDTO;
import com.estudio.dtos.request.TatuajeRequest;
import com.estudio.entities.TatuajesEntity;
import com.estudio.excepciones.AccesoDenegadoException;
import com.estudio.excepciones.PeticionInvalidaException;
import com.estudio.excepciones.RecursoNoEncontradoException;
import com.estudio.repositories.ICitasRepository;
import com.estudio.repositories.IClientesRepository;
import com.estudio.repositories.ITatuajesRepository;
import com.estudio.seguridad.UsuarioAutenticado;
import com.estudio.servicio.ITatuajesService;
import com.estudio.utils.Textos;

@Service
@Transactional(readOnly = true)
public class TatuajesService implements ITatuajesService {

	static final double PRECIO_BASE = 60.0;
	static final double SUPLEMENTO_COLOR = 15.0;

	private final ITatuajesRepository tatuajesRepository;
	private final ICitasRepository citasRepository;
	private final IClientesRepository clientesRepository;

	public TatuajesService(ITatuajesRepository tatuajesRepository, ICitasRepository citasRepository,
			IClientesRepository clientesRepository) {
		this.tatuajesRepository = tatuajesRepository;
		this.citasRepository = citasRepository;
		this.clientesRepository = clientesRepository;
	}

	@Override
	public List<TatuajesDTO> buscar(Integer id, String descripcion, Integer color, Double tamanoMin,
			Double precioMin) {
		return tatuajesRepository.buscar(id, Textos.vacioANull(descripcion), color, tamanoMin, precioMin)
				.stream().map(TatuajesDTO::desde).toList();
	}

	@Override
	public TatuajesDTO obtener(Integer id) {
		return TatuajesDTO.desde(buscarEntidad(id));
	}

	@Override
	@Transactional
	public TatuajesDTO crear(TatuajeRequest datos, UsuarioAutenticado usuario) {
		TatuajesEntity tatuaje = new TatuajesEntity();
		copiar(datos, tatuaje);
		if (!usuario.admin()) {
			tatuaje.setCreador(clientesRepository.getReferenceById(usuario.id()));
		}
		return TatuajesDTO.desde(tatuajesRepository.save(tatuaje));
	}

	@Override
	@Transactional
	public TatuajesDTO actualizar(TatuajeRequest datos, UsuarioAutenticado usuario) {
		if (datos.idTatuajes() == null) {
			throw new PeticionInvalidaException("El id del tatuaje es obligatorio");
		}
		TatuajesEntity tatuaje = buscarEntidad(datos.idTatuajes());
		if (!usuario.admin() && !puedeEditar(tatuaje, usuario.id())) {
			throw new AccesoDenegadoException("Solo puedes modificar tus propios diseños mientras no los use otro cliente");
		}
		copiar(datos, tatuaje);
		return TatuajesDTO.desde(tatuaje);
	}

	/**
	 * Precio del estudio: 60 € base, +15 € si es a color y un suplemento por
	 * tamaño (hasta 7 cm: +5 €; hasta 15 cm: +15 €; más de 15 cm: +30 €).
	 */
	@Override
	public double calcularPrecio(int color, double tamano) {
		double precio = PRECIO_BASE;
		if (color == 1) {
			precio += SUPLEMENTO_COLOR;
		}
		if (tamano <= 7) {
			precio += 5;
		} else if (tamano <= 15) {
			precio += 15;
		} else {
			precio += 30;
		}
		return precio;
	}

	/** Un cliente solo edita los diseños que creó y que ningún otro cliente usa en una cita. */
	private boolean puedeEditar(TatuajesEntity tatuaje, Integer idCliente) {
		boolean esCreador = tatuaje.getCreador() != null && idCliente.equals(tatuaje.getCreador().getIdClientes());
		return esCreador
				&& !citasRepository.existsByTatuajes_IdTatuajesAndCliente_IdClientesNot(tatuaje.getIdTatuajes(), idCliente);
	}

	private TatuajesEntity buscarEntidad(Integer id) {
		return tatuajesRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("Tatuaje", id));
	}

	private void copiar(TatuajeRequest datos, TatuajesEntity destino) {
		destino.setDescripcion(Textos.vacioANull(datos.descripcion()));
		destino.setColor(datos.color());
		destino.setTamano(datos.tamano());
		destino.setPrecio(calcularPrecio(datos.color(), datos.tamano())); // nunca se acepta del cliente
	}
}
