package com.estudio.seguridad;

/** Identidad mínima del usuario que hace la petición (sacada del JWT). */
public record UsuarioAutenticado(Integer id, boolean admin) {

	public boolean puedeVerDatosDe(Integer idCliente) {
		return admin || id.equals(idCliente);
	}
}
