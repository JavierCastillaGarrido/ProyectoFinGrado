package com.estudio.excepciones;

/** Se traduce a 404 Not Found. */
public class RecursoNoEncontradoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RecursoNoEncontradoException(String mensaje) {
		super(mensaje);
	}

	public static RecursoNoEncontradoException de(String recurso, Object id) {
		return new RecursoNoEncontradoException(recurso + " con id " + id + " no existe");
	}
}
