package com.estudio.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class ClientesEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Clientes")
	private Integer idClientes;

	@Column(name = "Nombre", nullable = false)
	private String nombre;

	@Column(name = "Apellidos", nullable = false)
	private String apellidos;

	@Column(name = "Telefono")
	private String telefono;

	@Column(name = "Email", nullable = false, unique = true)
	private String email;

	/** Hash BCrypt. Las entidades nunca se serializan: la API devuelve DTOs. */
	@JsonIgnore
	@Column(name = "Password")
	private String password;

	/** CLIENTE o ADMIN. */
	@Column(name = "Rol", nullable = false)
	private String rol = "CLIENTE";

	public ClientesEntity() {
	}

	public Integer getIdClientes() {
		return idClientes;
	}

	public void setIdClientes(Integer idClientes) {
		this.idClientes = idClientes;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRol() {
		return rol;
	}

	public void setRol(String rol) {
		this.rol = rol;
	}
}
