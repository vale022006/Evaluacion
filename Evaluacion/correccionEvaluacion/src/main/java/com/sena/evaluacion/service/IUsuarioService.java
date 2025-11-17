package com.sena.evaluacion.service;

import java.util.List;
import java.util.Optional;

import com.sena.evaluacion.model.Usuario;

public interface IUsuarioService {
	List<Usuario> findAll();

	Optional<Usuario> findById(Integer id);

	Optional<Usuario> findByEmail(String email);

	List<Usuario> findByNombre(String nombre);

	Usuario save(Usuario Usuario);

	Usuario update(Integer id, Usuario usuario);

	void deleteById(Integer id);

	boolean existsByEmail(String email);

	Usuario findByUsername(String username);

	long countUsuariosNoProfesionales();
}
