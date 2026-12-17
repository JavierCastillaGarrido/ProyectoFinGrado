package com.estudio.excepciones;

/** Se traduce a 403 Forbidden: autenticado, pero sin permiso sobre el recurso. */
public class AccesoDenegadoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public AccesoDenegadoException(String mensaje) {
		super(mensaje);
	}
}
