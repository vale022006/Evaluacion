package com.sena.evaluacion.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.service.IUsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // GET /api/usuarios  -> listar todos
    @GetMapping
    public List<Usuario> getAllUsuarios() {
        return usuarioService.findAll();
    }

    // GET /api/usuarios/{id} -> obtener uno por id
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> getUsuarioById(@PathVariable Integer id) {
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);
        return usuarioOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /api/usuarios -> crear usuario
    @PostMapping
    public ResponseEntity<?> createUsuario(@RequestBody Usuario usuario) {

        // Validar email único
        if (usuarioService.existsByEmail(usuario.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("El email ya está registrado");
        }

        // Encriptar contraseña si viene en texto plano
        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        // Fecha de registro
        if (usuario.getFecha_registro() == null) {
            usuario.setFecha_registro(LocalDateTime.now());
        }

        Usuario guardado = usuarioService.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // PUT /api/usuarios/{id} -> actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUsuario(@PathVariable Integer id,
                                           @RequestBody Usuario datosNuevos) {
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);
        if (!usuarioOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Usuario existente = usuarioOpt.get();

        // Validar email único (si cambia)
        if (!existente.getEmail().equals(datosNuevos.getEmail())
                && usuarioService.existsByEmail(datosNuevos.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("El correo electrónico ya está en uso");
        }

        existente.setNombre(datosNuevos.getNombre());
        existente.setEmail(datosNuevos.getEmail());
        existente.settelefono(datosNuevos.gettelefono());

        // Si viene password nueva en el JSON, la encriptamos
        if (datosNuevos.getPassword() != null && !datosNuevos.getPassword().isEmpty()) {
            existente.setPassword(passwordEncoder.encode(datosNuevos.getPassword()));
        }

        Usuario actualizado = usuarioService.save(existente);
        return ResponseEntity.ok(actualizado);
    }

    // DELETE /api/usuarios/{id} -> eliminar usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable Integer id) {
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);
        if (!usuarioOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        usuarioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}