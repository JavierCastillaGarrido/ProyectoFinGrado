package com.estudio.servicio;

/** Informes PDF generados en memoria bajo demanda (no se escriben en disco). */
public interface IInformesService {

	byte[] informeClientes();

	byte[] informeTatuadores();

	byte[] informeTatuajes();

	byte[] informeCitas();
}
