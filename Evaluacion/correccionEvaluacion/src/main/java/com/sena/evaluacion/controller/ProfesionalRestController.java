package com.sena.evaluacion.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.service.IProfesionalService;
import com.sena.evaluacion.service.IUsuarioService;

@RestController
@RequestMapping("/api/profesionales")
public class ProfesionalRestController {

    @Autowired
    private IProfesionalService profesionalService;

    @Autowired
    private IUsuarioService usuarioService;

    // GET /api/profesionales  -> lista todos los profesionales
    @GetMapping
    public List<Profesional> getAllProfesionales() {
        return profesionalService.findAll();
    }

    // GET /api/profesionales/{id} -> profesional por id
    @GetMapping("/{id}")
    public ResponseEntity<Profesional> getProfesionalById(@PathVariable Integer id) {
        Optional<Profesional> profesionalOpt = profesionalService.findById(id);
        return profesionalOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /api/profesionales/usuario/{usuarioId} -> profesional asociado a un usuario
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<Profesional> getProfesionalByUsuarioId(@PathVariable Integer usuarioId) {
        Optional<Profesional> profesionalOpt = profesionalService.findByUsuarioId(usuarioId);
        return profesionalOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /api/profesionales -> crear profesional
    // Espera un JSON con: usuarioId, especialidad, horario_disponible (opcional)
    @PostMapping
    public ResponseEntity<?> createProfesional(@RequestBody ProfesionalRequest request) {

        // Buscar usuario
        Optional<Usuario> usuarioOpt = usuarioService.findById(request.getUsuarioId());
        if (!usuarioOpt.isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Usuario con id " + request.getUsuarioId() + " no existe");
        }

        Profesional profesional = new Profesional();
        profesional.setUsuario(usuarioOpt.get());
        profesional.setEspecialidad(request.getEspecialidad());

        if (request.getHorario_disponible() != null) {
            profesional.setHorario_disponible(request.getHorario_disponible());
        } else {
            profesional.setHorario_disponible(LocalDateTime.now());
        }

        Profesional guardado = profesionalService.save(profesional);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // PUT /api/profesionales/{id} -> actualizar profesional
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfesional(@PathVariable Integer id,
                                               @RequestBody ProfesionalRequest request) {

        Optional<Profesional> profesionalOpt = profesionalService.findById(id);
        if (!profesionalOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Profesional profesional = profesionalOpt.get();

        // Si viene usuarioId, actualizar el usuario asociado
        if (request.getUsuarioId() != null) {
            Optional<Usuario> usuarioOpt = usuarioService.findById(request.getUsuarioId());
            if (!usuarioOpt.isPresent()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Usuario con id " + request.getUsuarioId() + " no existe");
            }
            profesional.setUsuario(usuarioOpt.get());
        }

        if (request.getEspecialidad() != null) {
            profesional.setEspecialidad(request.getEspecialidad());
        }

        if (request.getHorario_disponible() != null) {
            profesional.setHorario_disponible(request.getHorario_disponible());
        }

        Profesional actualizado = profesionalService.save(profesional);
        return ResponseEntity.ok(actualizado);
    }

    // DELETE /api/profesionales/{id} -> eliminar profesional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfesional(@PathVariable Integer id) {
        Optional<Profesional> profesionalOpt = profesionalService.findById(id);
        if (!profesionalOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        profesionalService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // DTO para requests (evitamos mandar Usuario completo desde Postman)
    public static class ProfesionalRequest {
        private Integer usuarioId;
        private String especialidad;
        private LocalDateTime horario_disponible;

        public Integer getUsuarioId() { return usuarioId; }
        public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

        public String getEspecialidad() { return especialidad; }
        public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

        public LocalDateTime getHorario_disponible() { return horario_disponible; }
        public void setHorario_disponible(LocalDateTime horario_disponible) { this.horario_disponible = horario_disponible; }
    }
}
