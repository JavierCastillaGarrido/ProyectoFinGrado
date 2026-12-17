package com.estudio.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Alta pública de un cliente (POST /clientes). El rol siempre será CLIENTE. */
public record ClienteRegistroRequest(
		@NotBlank(message = "El nombre es obligatorio")
		@Size(max = 45, message = "El nombre admite como máximo 45 caracteres")
		String nombre,

		@NotBlank(message = "Los apellidos son obligatorios")
		@Size(max = 45, message = "Los apellidos admiten como máximo 45 caracteres")
		String apellidos,

		@Pattern(regexp = "^$|^\\d{9}$", message = "El teléfono debe tener 9 dígitos")
		String telefono,

		@NotBlank(message = "El email es obligatorio")
		@Email(message = "El email no tiene un formato válido")
		@Size(max = 100, message = "El email admite como máximo 100 caracteres")
		String email,

		@NotBlank(message = "La contraseña es obligatoria")
		@Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
		String password) {
}
