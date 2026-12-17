package com.estudio.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.estudio.entities.TatuajesEntity;

public interface ITatuajesRepository extends JpaRepository<TatuajesEntity, Integer> {

	/**
	 * Filtros opcionales: un parámetro null no filtra.
	 * tamanoMin y precioMin son cotas inferiores (>=).
	 */
	@Query("SELECT t FROM TatuajesEntity t "
			+ "WHERE (:id IS NULL OR t.idTatuajes = :id) "
			+ "AND (:descripcion IS NULL OR t.descripcion LIKE CONCAT('%', :descripcion, '%')) "
			+ "AND (:color IS NULL OR t.color = :color) "
			+ "AND (:tamanoMin IS NULL OR t.tamano >= :tamanoMin) "
			+ "AND (:precioMin IS NULL OR t.precio >= :precioMin) "
			+ "ORDER BY t.idTatuajes")
	List<TatuajesEntity> buscar(
			@Param("id") Integer id,
			@Param("descripcion") String descripcion,
			@Param("color") Integer color,
			@Param("tamanoMin") Double tamanoMin,
			@Param("precioMin") Double precioMin);
}
