package com.sena.evaluacion.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.repository.ICitaRepository;

@Service
public class CitaServiceImplement implements ICitaService {

	@Autowired
	private ICitaRepository citaRepository;

	@Override
	public List<Cita> findAll() {
		return citaRepository.findAll();
	}

	@Override
	public Optional<Cita> findById(Integer id) {
		return citaRepository.findById(id);
	}

	@Override
	public List<Cita> findByUsuarioId(Integer usuarioId) {
		return citaRepository.findByUsuarioId(usuarioId);
	}

	@Override
	public List<Cita> findByProfesionalId(Integer profesionalId) {
		return citaRepository.findByProfesionalId(profesionalId);
	}

	@Override
	public List<Cita> findByServicioId(Integer servicioId) {
		return citaRepository.findByServicioId(servicioId);
	}

	@Override
	public List<Cita> findByEstado(String estado) {
		return citaRepository.findByEstado(estado);
	}

	@Override
	public List<Cita> findByFechaHoraBetween(LocalDateTime start, LocalDateTime end) {
		return citaRepository.findByFechaHoraBetween(start, end);
	}

	@Override
	public List<Cita> findByUsuarioIdAndEstado(Integer usuarioId, String estado) {
		return citaRepository.findByUsuarioIdAndEstado(usuarioId, estado);
	}

	@Override
	public Optional<Cita> findByFechaHoraAndProfesionalId(LocalDateTime fechaHora, Integer profesionalId) {
		return citaRepository.findByFechaHoraAndProfesionalId(fechaHora, profesionalId);
	}

	@Override
	public Cita save(Cita cita) {
		return citaRepository.save(cita);
	}

	// En tu CitaServiceImplement
	@Override
	public Cita update(Integer id, Cita cita) {
	    Optional<Cita> citaExistente = citaRepository.findById(id);
	    if (citaExistente.isPresent()) {
	        Cita citaActual = citaExistente.get();
	        citaActual.setFechaHora(cita.getFechaHora());
	        citaActual.setServicio(cita.getServicio());
	        citaActual.setProfesional(cita.getProfesional());
	        // No actualizamos usuario ni estado aquí
	        return citaRepository.save(citaActual);
	    }
	    return null;
	}

	@Override
	public void deleteById(Integer id) {
		citaRepository.deleteById(id);
	}
	

    @Override
    public long countByUsuarioIdAndEstado(Integer usuarioId, String estado) {
        return citaRepository.countByUsuarioIdAndEstado(usuarioId, estado);
    }
    
    @Override
    public long countByProfesionalIdAndEstado(Integer profesionalId, String estado) {
        return citaRepository.countByProfesionalIdAndEstado(profesionalId, estado);
    }
	


}