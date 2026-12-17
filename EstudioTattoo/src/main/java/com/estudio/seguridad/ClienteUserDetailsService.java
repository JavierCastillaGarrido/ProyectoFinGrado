package com.estudio.seguridad;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.estudio.entities.ClientesEntity;
import com.estudio.repositories.IClientesRepository;

/** Carga el usuario por email para el login con BCrypt. */
@Service
public class ClienteUserDetailsService implements UserDetailsService {

	private final IClientesRepository clientesRepository;

	public ClienteUserDetailsService(IClientesRepository clientesRepository) {
		this.clientesRepository = clientesRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		ClientesEntity cliente = clientesRepository.findByEmail(email)
				.filter(c -> c.getPassword() != null && !c.getPassword().isBlank())
				.orElseThrow(() -> new UsernameNotFoundException("Credenciales no válidas"));

		return User.withUsername(cliente.getEmail())
				.password(cliente.getPassword())
				.roles(cliente.getRol())
				.build();
	}
}
