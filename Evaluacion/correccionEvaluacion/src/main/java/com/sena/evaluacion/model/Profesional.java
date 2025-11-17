package com.sena.evaluacion.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "profesional")
public class Profesional {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String especialidad;
	private LocalDateTime horario_disponible;

	@OneToOne
	@JoinColumn(name = "usuario_id")
	private Usuario usuario;

	public Profesional() {

	}

	public Profesional(Integer id, String especialidad, LocalDateTime horario_disponible, Usuario usuario) {
		super();
		this.id = id;
		this.especialidad = especialidad;
		this.horario_disponible = horario_disponible;
		this.usuario = usuario;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String especialidad) {
		this.especialidad = especialidad;
	}

	public LocalDateTime getHorario_disponible() {
		return horario_disponible;
	}

	public void setHorario_disponible(LocalDateTime horario_disponible) {
		this.horario_disponible = horario_disponible;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario Usuario) {
		this.usuario = Usuario;
	}

	@Override
	public String toString() {
		return "Profesional [id=" + id + ", especialidad=" + especialidad + ", horario_disponible=" + horario_disponible
				+ "]";
	}

}
