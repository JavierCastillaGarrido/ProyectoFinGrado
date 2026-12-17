package com.estudio.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración PUENTE de la Fase 1.
 *
 * Al añadir spring-boot-starter-security, Spring bloquea por defecto todos los
 * endpoints (401 + contraseña generada). Esta clase mantiene la API abierta,
 * igual que antes, hasta que la Fase 2 la sustituya por la autenticación real
 * (BCrypt, /auth/login, roles y protección de endpoints de escritura).
 *
 * NO usar en producción.
 */
@Configuration
public class SeguridadTemporalConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.cors(Customizer.withDefaults())
			.csrf(csrf -> csrf.disable())
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
		return http.build();
	}
}
