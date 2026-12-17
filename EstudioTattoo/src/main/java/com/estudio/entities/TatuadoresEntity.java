package com.estudio.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tatuadores")
public class TatuadoresEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Tatuadores")
	private Integer idTatuadores;

	@Column(name = "Nombre", nullable = false)
	private String nombre;

	@Column(name = "Apellidos", nullable = false)
	private String apellidos;

	@Column(name = "Email", nullable = false, unique = true)
	private String email;

	@Column(name = "Especialidad")
	private String especialidad;

	@Column(name = "Descripcion")
	private String descripcion;

	@Column(name = "Activo", nullable = false)
	private Boolean activo = Boolean.TRUE;

	public TatuadoresEntity() {
	}

	public Integer getIdTatuadores() {
		return idTatuadores;
	}

	public void setIdTatuadores(Integer idTatuadores) {
		this.idTatuadores = idTatuadores;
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String especialidad) {
		this.especialidad = especialidad;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}
}
