package com.sena.evaluacion.model;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cita")
public class Cita {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private LocalDateTime fechaHora;
	private String estado;

	@ManyToOne
	private Usuario usuario;

	@ManyToOne
	private Servicio servicio;

	@ManyToOne
	private Profesional profesional;

	public Cita() {
	}

	public Cita(Integer id, LocalDateTime fechaHora, String estado, Usuario usuario, Servicio servicio,
			Profesional profesional) {
		super();
		this.id = id;
		this.fechaHora = fechaHora;
		this.estado = estado;
		this.usuario = usuario;
		this.servicio = servicio;
		this.profesional = profesional;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public LocalDateTime getFechaHora() {
		return fechaHora;
	}

	public void setFechaHora(LocalDateTime fechaHora) {
		this.fechaHora = fechaHora;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public Servicio getServicio() {
		return servicio;
	}

	public void setServicio(Servicio servicio) {
		this.servicio = servicio;
	}

	public Profesional getProfesional() {
		return profesional;
	}

	public void setProfesional(Profesional profesional) {
		this.profesional = profesional;
	}

	@Override
	public String toString() {
		return "cita [id=" + id + ", FechaHora=" + fechaHora + ", estado=" + estado + "]";
	}

}
