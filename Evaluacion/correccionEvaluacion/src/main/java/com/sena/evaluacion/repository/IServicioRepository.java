package com.sena.evaluacion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sena.evaluacion.model.Servicio;

@Repository
public interface IServicioRepository extends JpaRepository<Servicio, Integer> {
	List<Servicio> findByNombreContainingIgnoreCase(String nombre);

	List<Servicio> findByPrecioLessThanEqual(Double precio);

	Optional<Servicio> findByNombre(String nombre);
}