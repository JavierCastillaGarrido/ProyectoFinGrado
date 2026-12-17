package com.estudio.seguridad;

import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

/** Construye el {@link UsuarioAutenticado} a partir de la autenticación JWT. */
public final class UsuarioActual {

	public static final String ROL_ADMIN = "ADMIN";
	public static final String ROL_CLIENTE = "CLIENTE";

	private UsuarioActual() {
	}

	public static UsuarioAutenticado de(Authentication auth) {
		if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
			throw new InsufficientAuthenticationException("Se requiere autenticación");
		}
		boolean admin = auth.getAuthorities().stream()
				.anyMatch(a -> ("ROLE_" + ROL_ADMIN).equals(a.getAuthority()));
		return new UsuarioAutenticado(Integer.valueOf(jwt.getSubject()), admin);
	}
}
