package com.estudio.utils;

public final class Textos {

	private Textos() {
	}

	/** Convierte "" o espacios en null (los filtros vacíos del frontend no deben filtrar). */
	public static String vacioANull(String valor) {
		return (valor == null || valor.isBlank()) ? null : valor.trim();
	}
}
