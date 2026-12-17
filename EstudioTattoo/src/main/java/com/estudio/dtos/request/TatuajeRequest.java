package com.estudio.dtos.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Alta (POST) y edición (PUT, con idTatuajes) de un tatuaje. El precio NO se
 * acepta del cliente: siempre lo calcula el servidor a partir de color y tamaño.
 */
public record TatuajeRequest(
		Integer idTatuajes,

		@Size(max = 45, message = "La descripción admite como máximo 45 caracteres")
		String descripcion,

		@NotNull(message = "El color es obligatorio")
		@Min(value = 0, message = "El color debe ser 0 (negro) o 1 (color)")
		@Max(value = 1, message = "El color debe ser 0 (negro) o 1 (color)")
		Integer color,

		@NotNull(message = "El tamaño es obligatorio")
		@Positive(message = "El tamaño debe ser mayor que 0")
		Double tamano) {
}
