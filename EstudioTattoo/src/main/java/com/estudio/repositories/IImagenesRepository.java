package com.estudio.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.estudio.entities.ImagenesEntity;

public interface IImagenesRepository extends JpaRepository<ImagenesEntity, Integer> {

	/** Filtros opcionales: un parámetro null no filtra (antes "imagenes" era obligatorio). */
	@Query("SELECT i FROM ImagenesEntity i "
			+ "WHERE (:id IS NULL OR i.idImagen = :id) "
			+ "AND (:tatuador IS NULL OR i.tatuador.idTatuadores = :tatuador) "
			+ "AND (:descripcion IS NULL OR i.descripcion LIKE CONCAT('%', :descripcion, '%')) "
			+ "ORDER BY i.idImagen")
	List<ImagenesEntity> buscar(
			@Param("id") Integer id,
			@Param("tatuador") Integer tatuador,
			@Param("descripcion") String descripcion);
}
