package com.estudio.dtos.auth;

import com.estudio.dtos.ClientesDTO;

/** Respuesta de /auth/login: token Bearer y datos del usuario (sin contraseña). */
public record LoginResponse(
		String token,
		String tipo,
		long expiraEnSegundos,
		ClientesDTO usuario) {
}
