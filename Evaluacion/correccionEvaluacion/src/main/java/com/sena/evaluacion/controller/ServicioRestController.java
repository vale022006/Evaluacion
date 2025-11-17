package com.sena.evaluacion.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.service.IServicioService;

@RestController
@RequestMapping("/api/servicios")
public class ServicioRestController {

    @Autowired
    private IServicioService servicioService;

    // GET /api/servicios -> listar todos
    @GetMapping
    public List<Servicio> getAllServicios() {
        return servicioService.findAll();
    }

    // GET /api/servicios/{id} -> obtener uno por id
    @GetMapping("/{id}")
    public ResponseEntity<Servicio> getServicioById(@PathVariable Integer id) {
        Optional<Servicio> servicioOpt = servicioService.findById(id);
        return servicioOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /api/servicios -> crear servicio
    @PostMapping
    public ResponseEntity<Servicio> createServicio(@RequestBody Servicio servicio) {
        // id viene null, se genera en BD
        Servicio guardado = servicioService.save(servicio);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // PUT /api/servicios/{id} -> actualizar servicio
    @PutMapping("/{id}")
    public ResponseEntity<?> updateServicio(@PathVariable Integer id,
                                            @RequestBody Servicio datosNuevos) {
        Optional<Servicio> servicioOpt = servicioService.findById(id);
        if (!servicioOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Servicio existente = servicioOpt.get();
        // Actualizar campos
        existente.setNombre(datosNuevos.getNombre());
        existente.setDescripcion(datosNuevos.getDescripcion());
        existente.setDuracion(datosNuevos.getDuracion());
        existente.setPrecio(datosNuevos.getPrecio());

        Servicio actualizado = servicioService.save(existente);
        return ResponseEntity.ok(actualizado);
    }

    // DELETE /api/servicios/{id} -> eliminar servicio
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServicio(@PathVariable Integer id) {
        Optional<Servicio> servicioOpt = servicioService.findById(id);
        if (!servicioOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        servicioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}