package com.estudio.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.auth.LoginRequest;
import com.estudio.dtos.auth.LoginResponse;
import com.estudio.entities.ClientesEntity;
import com.estudio.repositories.IClientesRepository;
import com.estudio.seguridad.JwtService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final IClientesRepository clientesRepository;
	private final JwtService jwtService;

	public AuthController(AuthenticationManager authenticationManager, IClientesRepository clientesRepository,
			JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.clientesRepository = clientesRepository;
		this.jwtService = jwtService;
	}

	/** Valida email + contraseña (BCrypt) y devuelve un JWT Bearer. */
	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
		String email = request.email().trim().toLowerCase();
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
		} catch (AuthenticationException e) {
			// Mismo mensaje para email inexistente y contraseña errónea.
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("error", "Email o contraseña incorrectos"));
		}

		ClientesEntity cliente = clientesRepository.findByEmail(email).orElseThrow();
		String token = jwtService.generarToken(cliente);
		return ResponseEntity.ok(new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(),
				ClientesDTO.desde(cliente)));
	}
}
