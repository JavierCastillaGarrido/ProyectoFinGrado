package com.estudio.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tatuajes")
public class TatuajesEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Tatuajes")
	private Integer idTatuajes;

	@Column(name = "Descripcion")
	private String descripcion;

	/** 0 = negro, 1 = color. */
	@Column(name = "Color")
	private Integer color;

	/** Tamaño en cm. */
	@Column(name = "Tamano")
	private Double tamano;

	/** Precio en euros, calculado por el servidor. */
	@Column(name = "Precio")
	private Double precio;

	/** Cliente que diseñó el tatuaje; null para los del catálogo del estudio. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ID_Clientes")
	private ClientesEntity creador;

	public TatuajesEntity() {
	}

	public Integer getIdTatuajes() {
		return idTatuajes;
	}

	public void setIdTatuajes(Integer idTatuajes) {
		this.idTatuajes = idTatuajes;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getColor() {
		return color;
	}

	public void setColor(Integer color) {
		this.color = color;
	}

	public Double getTamano() {
		return tamano;
	}

	public void setTamano(Double tamano) {
		this.tamano = tamano;
	}

	public Double getPrecio() {
		return precio;
	}

	public void setPrecio(Double precio) {
		this.precio = precio;
	}

	public ClientesEntity getCreador() {
		return creador;
	}

	public void setCreador(ClientesEntity creador) {
		this.creador = creador;
	}
}
