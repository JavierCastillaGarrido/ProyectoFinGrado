package com.estudio.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.estudio.entities.CitasEntity;

public interface ICitasRepository extends JpaRepository<CitasEntity, Integer> {

	/** Filtros opcionales: un parámetro null no filtra. */
	@Query("SELECT c FROM CitasEntity c "
			+ "WHERE (:id IS NULL OR c.idCitas = :id) "
			+ "AND (:fecha IS NULL OR c.fecha = :fecha) "
			+ "AND (:cliente IS NULL OR c.cliente.idClientes = :cliente) "
			+ "AND (:tatuador IS NULL OR c.tatuador.idTatuadores = :tatuador) "
			+ "AND (:tatuaje IS NULL OR c.tatuajes.idTatuajes = :tatuaje) "
			+ "AND (:activo IS NULL OR c.activo = :activo) "
			+ "ORDER BY c.fecha, c.idCitas")
	List<CitasEntity> buscar(
			@Param("id") Integer id,
			@Param("fecha") LocalDate fecha,
			@Param("cliente") Integer cliente,
			@Param("tatuador") Integer tatuador,
			@Param("tatuaje") Integer tatuaje,
			@Param("activo") Boolean activo);

	/** Fechas con alguna cita activa (disponibilidad, sin datos de clientes). */
	@Query("SELECT DISTINCT c.fecha FROM CitasEntity c WHERE c.activo = true ORDER BY c.fecha")
	List<LocalDate> buscarFechasOcupadas();

	/** ¿Hay otra cita activa ese día? (excluyendo la propia al editar). */
	@Query("SELECT COUNT(c) FROM CitasEntity c WHERE c.activo = true AND c.fecha = :fecha "
			+ "AND (:excluir IS NULL OR c.idCitas <> :excluir)")
	long contarCitasActivasEnFecha(@Param("fecha") LocalDate fecha, @Param("excluir") Integer excluirIdCita);

	/** ¿Algún OTRO cliente tiene una cita con este tatuaje? */
	boolean existsByTatuajes_IdTatuajesAndCliente_IdClientesNot(Integer idTatuajes, Integer idClientes);
}
