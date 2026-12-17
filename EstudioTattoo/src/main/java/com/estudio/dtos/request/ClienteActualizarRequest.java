package com.estudio.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Edición de un cliente (PUT /clientes). Si "password" viene vacío o nulo se
 * conserva la contraseña actual. El rol no se puede cambiar por esta vía.
 */
public record ClienteActualizarRequest(
		@NotNull(message = "El id del cliente es obligatorio")
		Integer idClientes,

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

		@Pattern(regexp = "^$|^.{6,72}$", message = "La contraseña debe tener entre 6 y 72 caracteres")
		String password) {
}
