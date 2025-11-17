package com.sena.evaluacion.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.service.ICitaService;
import com.sena.evaluacion.service.IProfesionalService;
import com.sena.evaluacion.service.IServicioService;
import com.sena.evaluacion.service.IUsuarioService;
import jakarta.servlet.http.HttpSession;

@Controller
public class CitaController {
	   @Autowired
	    private ICitaService citaService;
	   
	   @Autowired
	    private IUsuarioService usuarioService;
	   
	   @Autowired
	    private IProfesionalService profesionalService;
	
	    
	    @Autowired
	    private IServicioService servicioService;
	   
	// Método ÚNICO para agendar y editar citas - CORREGIDO
    @PostMapping("/cliente/agendar-cita")
    public String agendarCita(
            @RequestParam(required = false) Integer id,  // Optional para edición
            @RequestParam Integer servicioId,
            @RequestParam Integer profesionalId,
            @RequestParam String fecha,
            @RequestParam String hora,
            HttpSession session, // 🔥 NUEVO: Agregar HttpSession
            RedirectAttributes redirectAttributes) {
        
        System.out.println("🎯 Método agendarCita - ID: " + id + " (Modo: " + (id != null ? "EDICIÓN" : "CREACIÓN") + ")");
        
        try {
            // 🔥 CORREGIDO: Obtener el usuario logueado de la sesión
            Integer usuarioId = (Integer) session.getAttribute("usuarioId");
            if (usuarioId == null) {
                redirectAttributes.addFlashAttribute("error", "No hay usuario logueado");
                return "redirect:/login/login";
            }
            
            System.out.println("👤 Usuario ID desde sesión: " + usuarioId);
            
            // Convertir fecha y hora a LocalDateTime
            LocalDateTime fechaHora = LocalDateTime.parse(fecha + "T" + hora);
            
            // Obtener los objetos completos
            Usuario usuario = usuarioService.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
                
            Servicio servicio = servicioService.findById(servicioId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
                
            Profesional profesional = profesionalService.findById(profesionalId)
                .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));
            
            // Verificar que el profesional tenga usuario
            if (profesional.getUsuario() == null) {
                throw new RuntimeException("El profesional no tiene usuario asociado");
            }
            
            if (id != null && id > 0) {
                // 🔄 MODO EDICIÓN
                System.out.println("✏️ Editando cita existente - ID: " + id);
                
                // Verificar que la cita existe y pertenece al usuario
                Optional<Cita> citaExistenteOpt = citaService.findById(id);
                if (!citaExistenteOpt.isPresent() || !citaExistenteOpt.get().getUsuario().getId().equals(usuarioId)) {
                    redirectAttributes.addFlashAttribute("error", "No se puede editar la cita");
                    return "redirect:/cliente/cliente";
                }
                
                // Crear cita actualizada
                Cita citaActualizada = new Cita();
                citaActualizada.setId(id);
                citaActualizada.setFechaHora(fechaHora);
                citaActualizada.setEstado(citaExistenteOpt.get().getEstado()); // Mantener estado actual
                citaActualizada.setUsuario(usuario);
                citaActualizada.setServicio(servicio);
                citaActualizada.setProfesional(profesional);
                
                citaService.update(id, citaActualizada);
                redirectAttributes.addFlashAttribute("success", "Cita actualizada correctamente");
                
            } else {
                // ➕ MODO CREACIÓN
                System.out.println("➕ Creando nueva cita para usuario: " + usuarioId);
                
                // Crear nueva cita
                Cita cita = new Cita();
                cita.setFechaHora(fechaHora);
                cita.setEstado("pendiente");
                cita.setUsuario(usuario);
                cita.setServicio(servicio);
                cita.setProfesional(profesional);
                
                citaService.save(cita);
                redirectAttributes.addFlashAttribute("success", "Cita agendada correctamente. Estado: Pendiente");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error en cita: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        
        return "redirect:/cliente/cliente";
    }
    
    
 // Método para obtener datos de cita para editar - CORREGIDO
    @GetMapping("/cliente/obtener-cita/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerCitaParaEditar(
            @PathVariable Integer id,
            HttpSession session) { // 🔥 NUEVO: Agregar HttpSession
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 🔥 CORREGIDO: Obtener el usuario logueado de la sesión
            Integer usuarioId = (Integer) session.getAttribute("usuarioId");
            if (usuarioId == null) {
                response.put("success", false);
                response.put("message", "No hay usuario logueado");
                return ResponseEntity.ok(response);
            }
            
            System.out.println("🔍 Obteniendo cita para editar - Cita ID: " + id + ", Usuario ID: " + usuarioId);
            
            Optional<Cita> citaOpt = citaService.findById(id);
            
            if (citaOpt.isPresent() && citaOpt.get().getUsuario().getId().equals(usuarioId)) {
                Cita cita = citaOpt.get();
                
                // Preparar datos para el modal
                Map<String, Object> citaData = new HashMap<>();
                citaData.put("id", cita.getId());
                citaData.put("servicioId", cita.getServicio().getId());
                citaData.put("profesionalId", cita.getProfesional().getId());
                citaData.put("fecha", cita.getFechaHora().toLocalDate().toString());
                citaData.put("hora", cita.getFechaHora().toLocalTime().toString().substring(0, 5)); // Formato HH:mm
                citaData.put("estado", cita.getEstado());
                
                response.put("success", true);
                response.put("cita", citaData);
                
                System.out.println("✅ Datos de cita obtenidos para edición - ID: " + id);
            } else {
                System.out.println("❌ Cita no encontrada o no pertenece al usuario");
                response.put("success", false);
                response.put("message", "Cita no encontrada");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error al obtener cita para editar: " + e.getMessage());
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
 // Método para eliminar cita - CORREGIDO
    @PostMapping("/cliente/eliminar-cita")
    public String eliminarCita(
            @RequestParam Integer id,
            HttpSession session, // 🔥 NUEVO: Agregar HttpSession
            RedirectAttributes redirectAttributes) {
        
        System.out.println("🗑️ Eliminando cita ID: " + id);
        
        try {
            // 🔥 CORREGIDO: Obtener el usuario logueado de la sesión
            Integer usuarioId = (Integer) session.getAttribute("usuarioId");
            if (usuarioId == null) {
                redirectAttributes.addFlashAttribute("error", "No hay usuario logueado");
                return "redirect:/login/login";
            }
            
            System.out.println("👤 Usuario ID desde sesión para eliminar: " + usuarioId);
            
            // Verificar que la cita existe y pertenece al usuario
            Optional<Cita> citaOpt = citaService.findById(id);
            
            if (citaOpt.isPresent() && citaOpt.get().getUsuario().getId().equals(usuarioId)) {
                citaService.deleteById(id);
                System.out.println("✅ Cita eliminada correctamente - ID: " + id);
                redirectAttributes.addFlashAttribute("success", "Cita eliminada correctamente");
            } else {
                System.out.println("❌ Cita no encontrada o no pertenece al usuario");
                redirectAttributes.addFlashAttribute("error", "No se puede eliminar la cita");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error al eliminar cita: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la cita: " + e.getMessage());
        }
        
        return "redirect:/cliente/cliente";
    }
}
