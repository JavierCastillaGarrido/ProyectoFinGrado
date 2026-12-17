package com.estudio.dtos.request;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

/**
 * Alta (POST) y edición (PUT, con idCitas) de una cita.
 * Para un usuario CLIENTE, idCliente se ignora y se usa el del token.
 */
public record CitaRequest(
		Integer idCitas,

		@NotNull(message = "La fecha es obligatoria (formato yyyy-MM-dd)")
		@FutureOrPresent(message = "La fecha no puede estar en el pasado")
		LocalDate fecha,

		Integer idCliente,

		@NotNull(message = "El tatuador es obligatorio")
		Integer idTatuador,

		@NotNull(message = "El tatuaje es obligatorio")
		Integer idTatuaje,

		Boolean activo) {

	public boolean activoOPorDefecto() {
		return activo == null || activo;
	}
}
