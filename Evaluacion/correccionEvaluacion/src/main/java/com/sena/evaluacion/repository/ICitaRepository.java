package com.sena.evaluacion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sena.evaluacion.model.Cita;

@Repository
public interface ICitaRepository extends JpaRepository<Cita, Integer> {

	List<Cita> findByUsuarioId(Integer usuarioId);

	List<Cita> findByProfesionalId(Integer profesionalId);

	List<Cita> findByServicioId(Integer servicioId);

	List<Cita> findByEstado(String estado);

	List<Cita> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);

	List<Cita> findByUsuarioIdAndEstado(Integer usuarioId, String estado);

	Optional<Cita> findByFechaHoraAndProfesionalId(LocalDateTime fechaHora, Integer profesionalId);
	
    long countByUsuarioIdAndEstado(Integer usuarioId, String estado);
    
    long countByProfesionalIdAndEstado(Integer profesionalId, String estado);

	

}