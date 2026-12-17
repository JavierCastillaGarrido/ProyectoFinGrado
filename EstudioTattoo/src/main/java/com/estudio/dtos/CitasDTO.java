package com.estudio.dtos;

import java.time.LocalDate;

import com.estudio.entities.CitasEntity;

/** Mismos nombres de campo que CitaRequest (idCliente, idTatuador, idTatuaje). */
public record CitasDTO(
		Integer idCitas,
		LocalDate fecha,
		Integer idCliente,
		Integer idTatuador,
		Integer idTatuaje,
		Boolean activo) {

	public static CitasDTO desde(CitasEntity e) {
		return new CitasDTO(e.getIdCitas(), e.getFecha(), e.getCliente().getIdClientes(),
				e.getTatuador().getIdTatuadores(), e.getTatuajes().getIdTatuajes(), e.getActivo());
	}
}
