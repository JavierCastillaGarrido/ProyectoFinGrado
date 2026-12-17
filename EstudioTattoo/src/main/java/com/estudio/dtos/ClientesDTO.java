package com.estudio.dtos;

import com.estudio.entities.ClientesEntity;

/** Datos públicos de un cliente. No incluye NUNCA la contraseña. */
public record ClientesDTO(
		Integer idClientes,
		String nombre,
		String apellidos,
		String telefono,
		String email,
		String rol) {

	public static ClientesDTO desde(ClientesEntity e) {
		return new ClientesDTO(e.getIdClientes(), e.getNombre(), e.getApellidos(), e.getTelefono(), e.getEmail(),
				e.getRol());
	}
}
