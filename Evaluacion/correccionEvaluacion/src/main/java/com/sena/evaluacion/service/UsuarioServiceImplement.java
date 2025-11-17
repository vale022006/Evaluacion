package com.sena.evaluacion.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.repository.IUsuarioRepository;

@Service
public class UsuarioServiceImplement implements IUsuarioService {

	@Autowired
	private IUsuarioRepository UsuarioRepository;

	@Override
	public List<Usuario> findAll() {
		return UsuarioRepository.findAll();
	}

	@Override
	public Optional<Usuario> findById(Integer id) {
		return UsuarioRepository.findById(id);
	}

	@Override
	public Optional<Usuario> findByEmail(String email) {
		return UsuarioRepository.findByEmail(email);
	}

	@Override
	public List<Usuario> findByNombre(String nombre) {
		return UsuarioRepository.findByNombreContainingIgnoreCase(nombre);
	}


	@Override
	public Usuario save(Usuario usuario) {
	    System.out.println("Guardando usuario en servicio - ID: " + usuario.getId());
	    Usuario usuarioGuardado = UsuarioRepository.save(usuario);
	    System.out.println("Usuario guardado - ID: " + usuarioGuardado.getId());
	    return usuarioGuardado;
	}
	
	
	@Override
	public Usuario update(Integer id, Usuario usuario) {
	    System.out.println("🔧 Service - Actualizando usuario ID: " + id);
	    Optional<Usuario> usuarioExistente = UsuarioRepository.findById(id);
	    
	    if (usuarioExistente.isPresent()) {
	        Usuario usuarioActual = usuarioExistente.get();
	        System.out.println("🔧 Usuario encontrado: " + usuarioActual.getNombre());
	        
	        usuarioActual.setNombre(usuario.getNombre());
	        usuarioActual.setEmail(usuario.getEmail());
	        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
	            usuarioActual.setPassword(usuario.getPassword());
	        }
	        usuarioActual.settelefono(usuario.gettelefono());
	        
	        System.out.println("🔧 Nuevos datos:");
	        System.out.println("🔧 - Nombre: " + usuario.getNombre());
	        System.out.println("🔧 - Email: " + usuario.getEmail());
	        System.out.println("🔧 - Teléfono: " + usuario.gettelefono());
	        
	        Usuario guardado = UsuarioRepository.save(usuarioActual);
	        System.out.println("🔧 Usuario guardado exitosamente");
	        return guardado;
	    }
	    
	    System.out.println("❌ Service - Usuario no encontrado con ID: " + id);
		return UsuarioRepository.save(usuario);
	}



	@Override
	public void deleteById(Integer id) {
		UsuarioRepository.deleteById(id);
	}

	@Override
	public boolean existsByEmail(String email) {
		return UsuarioRepository.existsByEmail(email);
	}

	@Override
	public Usuario findByUsername(String username) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public long countUsuariosNoProfesionales() {
		// TODO Auto-generated method stub
		return 0;
	}

}