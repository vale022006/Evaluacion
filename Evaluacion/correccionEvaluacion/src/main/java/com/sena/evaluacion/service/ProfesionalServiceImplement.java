package com.sena.evaluacion.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.repository.IProfesionalRepository;
import com.sena.evaluacion.repository.IUsuarioRepository;

@Service
public class ProfesionalServiceImplement implements IProfesionalService {

	@Autowired
	private IProfesionalRepository profesionalRepository;
	
	@Autowired
	private IUsuarioRepository usuarioRepository;

	@Override
	public List<Profesional> findAll() {
		return profesionalRepository.findAll();
	}

	@Override
	public Optional<Profesional> findById(Integer id) {
		return profesionalRepository.findById(id);
	}

	@Override
	public List<Profesional> findByEspecialidad(String especialidad) {
		return profesionalRepository.findByEspecialidad(especialidad);
	}

	@Override
	public Optional<Profesional> findByUsuarioId(Integer usuarioId) {
	    // Este método debería usar el repository
	    List<Profesional> profesionales = profesionalRepository.findByUsuarioId(usuarioId);
	    return profesionales.isEmpty() ? Optional.empty() : Optional.of(profesionales.get(0));
	}

	@Override
	public Profesional save(Profesional profesional) {
		return profesionalRepository.save(profesional);
	}

	@Override
	public Profesional update(Integer id, Profesional profesional) {
		Optional<Profesional> profesionalExistente = profesionalRepository.findById(id);
		if (profesionalExistente.isPresent()) {
			Profesional profesionalActual = profesionalExistente.get();
			profesionalActual.setEspecialidad(profesional.getEspecialidad());
			profesionalActual.setHorario_disponible(profesional.getHorario_disponible());
			profesionalActual.setUsuario(profesional.getUsuario());
			return profesionalRepository.save(profesionalActual);
		}
		return null;
	}

	@Override
	public void deleteById(Integer id) {
		profesionalRepository.deleteById(id);
	}
	
	 // Pacientes = todos los usuarios - usuarios que son profesionales
    @Override
    public long countUsuariosNoProfesionales() {
        long totalUsuarios = usuarioRepository.count();
        long totalProfesionales = profesionalRepository.count();
        return totalUsuarios - totalProfesionales;
    }
}