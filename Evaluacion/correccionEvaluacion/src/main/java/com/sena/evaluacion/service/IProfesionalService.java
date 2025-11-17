package com.sena.evaluacion.service;

import java.util.List;
import java.util.Optional;

import com.sena.evaluacion.model.Profesional;

public interface IProfesionalService {

	List<Profesional> findAll();

	Optional<Profesional> findById(Integer id);

	List<Profesional> findByEspecialidad(String especialidad);

	Optional<Profesional> findByUsuarioId(Integer usuarioId);

	Profesional save(Profesional profesional);

	Profesional update(Integer id, Profesional profesional);

	void deleteById(Integer id);

	long countUsuariosNoProfesionales();
}