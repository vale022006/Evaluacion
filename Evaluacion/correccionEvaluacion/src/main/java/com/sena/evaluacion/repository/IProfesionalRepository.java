package com.sena.evaluacion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sena.evaluacion.model.Profesional;

@Repository
public interface IProfesionalRepository extends JpaRepository<Profesional, Integer> {

	List<Profesional> findByEspecialidad(String especialidad);

	List<Profesional> findByUsuarioId(Integer usuarioId);

	Optional<Profesional> findByUsuarioIdAndEspecialidad(Integer usuarioId, String especialidad);
}