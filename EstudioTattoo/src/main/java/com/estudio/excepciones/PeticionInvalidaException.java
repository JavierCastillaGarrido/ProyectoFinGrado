package com.estudio.excepciones;

/** Se traduce a 400 Bad Request por una regla de negocio. */
public class PeticionInvalidaException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PeticionInvalidaException(String mensaje) {
		super(mensaje);
	}
}
