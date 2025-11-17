package com.sena.evaluacion.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Usuario;

public interface ICitaService {

	List<Cita> findAll();

	Optional<Cita> findById(Integer id);

	List<Cita> findByUsuarioId(Integer usuarioId);

	List<Cita> findByProfesionalId(Integer profesionalId);

	List<Cita> findByServicioId(Integer servicioId);

	List<Cita> findByEstado(String estado);

	List<Cita> findByFechaHoraBetween(LocalDateTime start, LocalDateTime end);

	List<Cita> findByUsuarioIdAndEstado(Integer usuarioId, String estado);

	Optional<Cita> findByFechaHoraAndProfesionalId(LocalDateTime fechaHora, Integer profesionalId);

	Cita save(Cita cita);

	Cita update(Integer id, Cita cita);

	void deleteById(Integer id);
	
	long countByUsuarioIdAndEstado(Integer usuarioId, String estado);
	
	long countByProfesionalIdAndEstado(Integer profesionalId, String estado);

}