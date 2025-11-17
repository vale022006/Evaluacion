package com.sena.evaluacion.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.service.ICitaService;
import com.sena.evaluacion.service.IUsuarioService;
import com.sena.evaluacion.service.IServicioService;
import com.sena.evaluacion.service.IProfesionalService;

@RestController
@RequestMapping("/api/citas")
public class CitaRestController {

    @Autowired
    private ICitaService citaService;

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IServicioService servicioService;

    @Autowired
    private IProfesionalService profesionalService;

    // ========= GET TODOS =========
    // GET /api/citas
    @GetMapping
    public List<Cita> getAllCitas() {
        return citaService.findAll();
    }

    // ========= GET POR ID =========
    // GET /api/citas/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Cita> getCitaById(@PathVariable Integer id) {
        Optional<Cita> citaOpt = citaService.findById(id);
        return citaOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ========= POST CREAR =========
    // POST /api/citas
    @PostMapping
    public ResponseEntity<?> createCita(@RequestBody CitaRequest request) {
        try {
            // Validar usuario
            Usuario usuario = usuarioService.findById(request.getUsuarioId())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Validar servicio
            Servicio servicio = servicioService.findById(request.getServicioId())
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

            // Validar profesional
            Profesional profesional = profesionalService.findById(request.getProfesionalId())
                    .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));

            // Construir LocalDateTime
            LocalDateTime fechaHora = request.getFechaHora();
            if (fechaHora == null) {
                throw new RuntimeException("fechaHora es obligatoria");
            }

            Cita cita = new Cita();
            cita.setFechaHora(fechaHora);
            cita.setEstado(request.getEstado() != null ? request.getEstado() : "pendiente");
            cita.setUsuario(usuario);
            cita.setServicio(servicio);
            cita.setProfesional(profesional);

            Cita guardada = citaService.save(cita);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardada);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error al crear cita: " + e.getMessage());
        }
    }

    // ========= PUT ACTUALIZAR =========
    // PUT /api/citas/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCita(@PathVariable Integer id,
                                        @RequestBody CitaRequest request) {
        try {
            Optional<Cita> citaOpt = citaService.findById(id);
            if (!citaOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            Cita cita = citaOpt.get();

            // Actualizar relaciones si vienen en el request
            if (request.getUsuarioId() != null) {
                Usuario usuario = usuarioService.findById(request.getUsuarioId())
                        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                cita.setUsuario(usuario);
            }

            if (request.getServicioId() != null) {
                Servicio servicio = servicioService.findById(request.getServicioId())
                        .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
                cita.setServicio(servicio);
            }

            if (request.getProfesionalId() != null) {
                Profesional profesional = profesionalService.findById(request.getProfesionalId())
                        .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));
                cita.setProfesional(profesional);
            }

            if (request.getFechaHora() != null) {
                cita.setFechaHora(request.getFechaHora());
            }

            if (request.getEstado() != null) {
                cita.setEstado(request.getEstado());
            }

            Cita actualizada = citaService.save(cita);
            return ResponseEntity.ok(actualizada);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Error al actualizar cita: " + e.getMessage());
        }
    }

    // ========= DELETE ELIMINAR =========
    // DELETE /api/citas/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCita(@PathVariable Integer id) {
        Optional<Cita> citaOpt = citaService.findById(id);
        if (!citaOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        citaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ========= DTO PARA REQUEST =========
    public static class CitaRequest {
        private Integer usuarioId;
        private Integer servicioId;
        private Integer profesionalId;
        private LocalDateTime fechaHora;
        private String estado; // "pendiente", "confirmada", "cancelada"

        public Integer getUsuarioId() { return usuarioId; }
        public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

        public Integer getServicioId() { return servicioId; }
        public void setServicioId(Integer servicioId) { this.servicioId = servicioId; }

        public Integer getProfesionalId() { return profesionalId; }
        public void setProfesionalId(Integer profesionalId) { this.profesionalId = profesionalId; }

        public LocalDateTime getFechaHora() { return fechaHora; }
        public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
    }
}