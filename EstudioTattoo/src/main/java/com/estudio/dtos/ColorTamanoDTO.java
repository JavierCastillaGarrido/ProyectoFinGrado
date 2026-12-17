package com.estudio.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Entrada de /tatuajes/calcularPrecio. */
public class ColorTamanoDTO {

	@NotNull(message = "El color es obligatorio")
	@Min(value = 0, message = "El color debe ser 0 (negro) o 1 (color)")
	@Max(value = 1, message = "El color debe ser 0 (negro) o 1 (color)")
	private Integer color;

	@NotNull(message = "El tamaño es obligatorio")
	@Positive(message = "El tamaño debe ser mayor que 0")
	private Double tamano;

	public ColorTamanoDTO() {
		super();
	}

	public ColorTamanoDTO(Integer color, Double tamano) {
		super();
		this.color = color;
		this.tamano = tamano;
	}

	public Integer getColor() {
		return color;
	}

	public void setColor(Integer color) {
		this.color = color;
	}

	public Double getTamano() {
		return tamano;
	}

	public void setTamano(Double tamano) {
		this.tamano = tamano;
	}

}
