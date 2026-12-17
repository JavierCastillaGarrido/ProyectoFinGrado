package com.estudio.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta (POST) y edición (PUT, con idTatuadores) de un tatuador. Solo ADMIN. */
public record TatuadorRequest(
		Integer idTatuadores,

		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 45, message = "El nombre admite como máximo 45 caracteres")
		String nombre,

		@NotBlank(message = "Los apellidos son obligatorios")
		@Size(max = 45, message = "Los apellidos admiten como máximo 45 caracteres")
		String apellidos,

		@NotBlank(message = "El email es obligatorio")
		@Email(message = "El email no tiene un formato válido")
		@Size(max = 100, message = "El email admite como máximo 100 caracteres")
		String email,

		@Size(max = 45, message = "La especialidad admite como máximo 45 caracteres")
		String especialidad,

		@Size(max = 1000, message = "La descripción admite como máximo 1000 caracteres")
		String descripcion,

		@Min(value = 0, message = "activo debe ser 0 o 1")
		@Max(value = 1, message = "activo debe ser 0 o 1")
		Integer activo) {

	public int activoOPorDefecto() {
		return activo == null ? 1 : activo;
	}
}
