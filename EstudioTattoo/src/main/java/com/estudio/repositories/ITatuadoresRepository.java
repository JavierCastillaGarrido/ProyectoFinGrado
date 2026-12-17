package com.estudio.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.estudio.entities.TatuadoresEntity;

public interface ITatuadoresRepository extends JpaRepository<TatuadoresEntity, Integer> {

	/** Filtros opcionales: un parámetro null no filtra. */
	@Query("SELECT t FROM TatuadoresEntity t "
			+ "WHERE (:id IS NULL OR t.idTatuadores = :id) "
			+ "AND (:nombre IS NULL OR t.nombre LIKE CONCAT('%', :nombre, '%')) "
			+ "AND (:apellidos IS NULL OR t.apellidos LIKE CONCAT('%', :apellidos, '%')) "
			+ "AND (:email IS NULL OR t.email LIKE CONCAT('%', :email, '%')) "
			+ "AND (:especialidad IS NULL OR t.especialidad LIKE CONCAT('%', :especialidad, '%')) "
			+ "AND (:descripcion IS NULL OR t.descripcion LIKE CONCAT('%', :descripcion, '%')) "
			+ "AND (:activo IS NULL OR t.activo = :activo) "
			+ "ORDER BY t.idTatuadores")
	List<TatuadoresEntity> buscar(
			@Param("id") Integer id,
			@Param("nombre") String nombre,
			@Param("apellidos") String apellidos,
			@Param("email") String email,
			@Param("especialidad") String especialidad,
			@Param("descripcion") String descripcion,
			@Param("activo") Boolean activo);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdTatuadoresNot(String email, Integer idTatuadores);
}
