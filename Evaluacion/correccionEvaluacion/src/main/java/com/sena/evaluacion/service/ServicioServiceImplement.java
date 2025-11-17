package com.sena.evaluacion.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.repository.IServicioRepository;

import jakarta.transaction.Transactional;

@Service
public class ServicioServiceImplement implements IServicioService {

	@Autowired
	private IServicioRepository ServicioRepository;

	@Override
	public List<Servicio> findAll() {
		return ServicioRepository.findAll();
	}

	@Override
	public Optional<Servicio> findById(Integer id) {
		return ServicioRepository.findById(id);
	}

	@Override
	public List<Servicio> findByNombre(String nombre) {
		return ServicioRepository.findByNombreContainingIgnoreCase(nombre);
	}

	@Override
	public List<Servicio> findByPrecioLessThanEqual(Double precio) {
		return ServicioRepository.findByPrecioLessThanEqual(precio);
	}

	@Override
	public Optional<Servicio> findByNombreExacto(String nombre) {
		return ServicioRepository.findByNombre(nombre);
	}

	@Override
	public Servicio save(Servicio Servicio) {
		return ServicioRepository.save(Servicio);
	}

	@Override
	public Servicio update(Integer id, Servicio servicio) {
		Optional<Servicio> ServicioExistente = ServicioRepository.findById(id);
		if (ServicioExistente.isPresent()) {
			Servicio ServicioActual = ServicioExistente.get();
			ServicioActual.setNombre(servicio.getNombre());
			ServicioActual.setDescripcion(servicio.getDescripcion());
			ServicioActual.setDuracion(servicio.getDuracion());
			ServicioActual.setPrecio(servicio.getPrecio());
			return ServicioRepository.save(ServicioActual);
		}
		return null;
	}

	@Override
	public void deleteById(Integer id) {
		ServicioRepository.deleteById(id);
	}
	
	@Override
	@Transactional
	public void agregarServicioAProfesional(String emailUsuario, String nombre, String descripcion, String duracion, Double precio) {
	    // Solo crear y guardar el servicio sin relaciones
	    Servicio servicio = new Servicio();
	    servicio.setNombre(nombre);
	    servicio.setDescripcion(descripcion);
	    servicio.setDuracion(duracion);
	    servicio.setPrecio(precio);
	    
	    // Guardar el servicio
	    ServicioRepository.save(servicio);
	}

	@Override
	public boolean existsById(Integer id) {
		// TODO Auto-generated method stub
		return false;
	}
}
