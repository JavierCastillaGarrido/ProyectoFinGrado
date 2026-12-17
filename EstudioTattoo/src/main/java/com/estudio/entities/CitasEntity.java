package com.estudio.entities;

import java.time.LocalDate;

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
@Table(name = "citas")
public class CitasEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_Citas")
	private Integer idCitas;

	@Column(name = "Fecha", nullable = false)
	private LocalDate fecha;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ID_Clientes")
	private ClientesEntity cliente;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ID_Tatuadores")
	private TatuadoresEntity tatuador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ID_Tatuajes")
	private TatuajesEntity tatuajes;

	@Column(name = "Activo", nullable = false)
	private Boolean activo = Boolean.TRUE;

	public CitasEntity() {
	}

	public Integer getIdCitas() {
		return idCitas;
	}

	public void setIdCitas(Integer idCitas) {
		this.idCitas = idCitas;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public ClientesEntity getCliente() {
		return cliente;
	}

	public void setCliente(ClientesEntity cliente) {
		this.cliente = cliente;
	}

	public TatuadoresEntity getTatuador() {
		return tatuador;
	}

	public void setTatuador(TatuadoresEntity tatuador) {
		this.tatuador = tatuador;
	}

	public TatuajesEntity getTatuajes() {
		return tatuajes;
	}

	public void setTatuajes(TatuajesEntity tatuajes) {
		this.tatuajes = tatuajes;
	}

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}
}
