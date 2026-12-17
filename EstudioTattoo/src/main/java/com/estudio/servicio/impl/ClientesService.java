package com.estudio.servicio.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.request.ClienteActualizarRequest;
import com.estudio.dtos.request.ClienteRegistroRequest;
import com.estudio.entities.ClientesEntity;
import com.estudio.excepciones.AccesoDenegadoException;
import com.estudio.excepciones.ConflictoException;
import com.estudio.excepciones.RecursoNoEncontradoException;
import com.estudio.repositories.IClientesRepository;
import com.estudio.seguridad.UsuarioActual;
import com.estudio.seguridad.UsuarioAutenticado;
import com.estudio.servicio.IClientesService;
import com.estudio.utils.Textos;

@Service
@Transactional(readOnly = true)
public class ClientesService implements IClientesService {

	private final IClientesRepository clientesRepository;
	private final PasswordEncoder passwordEncoder;

	public ClientesService(IClientesRepository clientesRepository, PasswordEncoder passwordEncoder) {
		this.clientesRepository = clientesRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public List<ClientesDTO> buscar(Integer id, String nombre, String apellidos, String telefono, String email) {
		return clientesRepository.buscar(id, Textos.vacioANull(nombre), Textos.vacioANull(apellidos),
				Textos.vacioANull(telefono), Textos.vacioANull(email))
				.stream().map(ClientesDTO::desde).toList();
	}

	@Override
	public ClientesDTO obtener(Integer id, UsuarioAutenticado usuario) {
		comprobarAcceso(id, usuario);
		return ClientesDTO.desde(buscarEntidad(id));
	}

	@Override
	@Transactional
	public ClientesDTO registrar(ClienteRegistroRequest datos) {
		String email = normalizarEmail(datos.email());
		if (clientesRepository.existsByEmail(email)) {
			throw new ConflictoException("Ya existe un cliente con ese email");
		}

		ClientesEntity cliente = new ClientesEntity();
		cliente.setNombre(datos.nombre().trim());
		cliente.setApellidos(datos.apellidos().trim());
		cliente.setTelefono(Textos.vacioANull(datos.telefono()));
		cliente.setEmail(email);
		cliente.setPassword(passwordEncoder.encode(datos.password()));
		cliente.setRol(UsuarioActual.ROL_CLIENTE);

		return ClientesDTO.desde(clientesRepository.save(cliente));
	}

	@Override
	@Transactional
	public ClientesDTO actualizar(ClienteActualizarRequest datos, UsuarioAutenticado usuario) {
		comprobarAcceso(datos.idClientes(), usuario);
		ClientesEntity cliente = buscarEntidad(datos.idClientes());

		String email = normalizarEmail(datos.email());
		if (clientesRepository.existsByEmailAndIdClientesNot(email, cliente.getIdClientes())) {
			throw new ConflictoException("Ya existe un cliente con ese email");
		}

		cliente.setNombre(datos.nombre().trim());
		cliente.setApellidos(datos.apellidos().trim());
		cliente.setTelefono(Textos.vacioANull(datos.telefono()));
		cliente.setEmail(email);
		if (Textos.vacioANull(datos.password()) != null) {
			cliente.setPassword(passwordEncoder.encode(datos.password()));
		}
		return ClientesDTO.desde(cliente);
	}

	private ClientesEntity buscarEntidad(Integer id) {
		return clientesRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("Cliente", id));
	}

	private static void comprobarAcceso(Integer idCliente, UsuarioAutenticado usuario) {
		if (!usuario.puedeVerDatosDe(idCliente)) {
			throw new AccesoDenegadoException("No puedes acceder a los datos de otro cliente");
		}
	}

	private static String normalizarEmail(String email) {
		return email.trim().toLowerCase();
	}
}
