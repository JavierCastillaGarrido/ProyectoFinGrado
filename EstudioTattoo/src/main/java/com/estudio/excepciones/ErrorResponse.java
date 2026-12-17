package com.estudio.excepciones;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Cuerpo JSON homogéneo para todas las respuestas de error de la API. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
		Instant timestamp,
		int status,
		String error,
		String mensaje,
		String ruta,
		Map<String, String> errores) {
}
