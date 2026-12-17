package com.estudio.excepciones;

/** Se traduce a 409 Conflict (p. ej. email duplicado). */
public class ConflictoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ConflictoException(String mensaje) {
		super(mensaje);
	}
}
