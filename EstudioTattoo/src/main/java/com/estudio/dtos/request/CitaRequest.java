package com.estudio.dtos.request;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

		@Min(value = 0, message = "activo debe ser 0 o 1")
		@Max(value = 1, message = "activo debe ser 0 o 1")
		Integer activo) {

	public int activoOPorDefecto() {
		return activo == null ? 1 : activo;
	}
}
