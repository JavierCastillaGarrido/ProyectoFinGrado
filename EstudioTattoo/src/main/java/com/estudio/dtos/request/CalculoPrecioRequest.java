package com.estudio.dtos.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Entrada de POST /tatuajes/calcularPrecio. */
public record CalculoPrecioRequest(
		@NotNull(message = "El color es obligatorio")
		@Min(value = 0, message = "El color debe ser 0 (negro) o 1 (color)")
		@Max(value = 1, message = "El color debe ser 0 (negro) o 1 (color)")
		Integer color,

		@NotNull(message = "El tamaño es obligatorio")
		@Positive(message = "El tamaño debe ser mayor que 0")
		Double tamano) {
}
