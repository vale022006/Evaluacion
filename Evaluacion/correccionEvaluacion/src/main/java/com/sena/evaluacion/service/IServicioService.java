package com.sena.evaluacion.service;

import java.util.List;
import java.util.Optional;

import com.sena.evaluacion.model.Servicio;

public interface IServicioService {

	List<Servicio> findAll();

	Optional<Servicio> findById(Integer id);

	List<Servicio> findByNombre(String nombre);

	List<Servicio> findByPrecioLessThanEqual(Double precio);

	Optional<Servicio> findByNombreExacto(String nombre);

	Servicio save(Servicio Servicio);

	Servicio update(Integer id, Servicio servicio);

	void deleteById(Integer id);
	
	void agregarServicioAProfesional(String emailProfesional, String nombre, String descripcion, String duracion, Double precio);

	boolean existsById(Integer id);


}