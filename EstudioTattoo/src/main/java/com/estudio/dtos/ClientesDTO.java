package com.estudio.dtos;

import com.estudio.entities.ClientesEntity;

/** Datos públicos de un cliente. No incluye NUNCA la contraseña. */
public class ClientesDTO {

	private Integer idClientes;
	private String nombre;
	private String apellidos;
	private String telefono;
	private String email;
	private String rol;

	public ClientesDTO() {
		super();
	}

	public ClientesDTO(Integer idClientes, String nombre, String apellidos, String telefono, String email,
			String rol) {
		super();
		this.idClientes = idClientes;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.telefono = telefono;
		this.email = email;
		this.rol = rol;
	}

	public static ClientesDTO desde(ClientesEntity e) {
		return new ClientesDTO(e.getIdClientes(), e.getNombre(), e.getApellidos(), e.getTelefono(), e.getEmail(),
				e.getRol());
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

	public String getRol() {
		return rol;
	}

	public void setRol(String rol) {
		this.rol = rol;
	}

}
