package com.estudio.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.estudio.entities.ClientesEntity;

public interface IClientesRepository extends JpaRepository<ClientesEntity, Integer> {

	/** Filtros opcionales: un parámetro null no filtra. La contraseña nunca es filtrable. */
	@Query("SELECT c FROM ClientesEntity c "
			+ "WHERE (:id IS NULL OR c.idClientes = :id) "
			+ "AND (:nombre IS NULL OR c.nombre LIKE CONCAT('%', :nombre, '%')) "
			+ "AND (:apellidos IS NULL OR c.apellidos LIKE CONCAT('%', :apellidos, '%')) "
			+ "AND (:telefono IS NULL OR c.telefono LIKE CONCAT('%', :telefono, '%')) "
			+ "AND (:email IS NULL OR c.email LIKE CONCAT('%', :email, '%')) "
			+ "ORDER BY c.idClientes")
	List<ClientesEntity> buscar(
			@Param("id") Integer id,
			@Param("nombre") String nombre,
			@Param("apellidos") String apellidos,
			@Param("telefono") String telefono,
			@Param("email") String email);

	Optional<ClientesEntity> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdClientesNot(String email, Integer idClientes);
}
