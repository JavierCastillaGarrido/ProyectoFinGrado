package com.estudio.seguridad;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

/** Utilidades para consultar el usuario autenticado a partir del JWT. */
public final class UsuarioActual {

	public static final String ROL_ADMIN = "ADMIN";
	public static final String ROL_CLIENTE = "CLIENTE";

	private UsuarioActual() {
	}

	public static Integer id(Authentication auth) {
		if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
			return Integer.valueOf(jwt.getSubject());
		}
		throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
	}

	public static boolean esAdmin(Authentication auth) {
		return auth != null && auth.getAuthorities().stream()
				.anyMatch(a -> ("ROLE_" + ROL_ADMIN).equals(a.getAuthority()));
	}

	/** Lanza 403 si el usuario no es ADMIN ni el propietario del recurso. */
	public static void exigirPropietarioOAdmin(Authentication auth, Integer idClientePropietario) {
		if (!esAdmin(auth) && !id(auth).equals(idClientePropietario)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso sobre este recurso");
		}
	}
}
