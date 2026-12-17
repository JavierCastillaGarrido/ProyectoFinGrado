package com.estudio.seguridad;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.estudio.entities.ClientesEntity;

/** Emite los JWT que devuelve /auth/login. */
@Service
public class JwtService {

	public static final String CLAIM_ROLES = "roles";
	public static final String CLAIM_EMAIL = "email";
	private static final String ISSUER = "estudio-tattoo-api";

	private final JwtEncoder encoder;
	private final long expirationMinutes;

	public JwtService(JwtEncoder encoder, @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
		this.encoder = encoder;
		this.expirationMinutes = expirationMinutes;
	}

	public String generarToken(ClientesEntity cliente) {
		Instant ahora = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(ISSUER)
				.issuedAt(ahora)
				.expiresAt(ahora.plus(expirationMinutes, ChronoUnit.MINUTES))
				.subject(cliente.getIdClientes().toString())
				.claim(CLAIM_EMAIL, cliente.getEmail())
				.claim(CLAIM_ROLES, List.of(cliente.getRol()))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public long getExpirationSeconds() {
		return expirationMinutes * 60;
	}
}
