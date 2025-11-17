package com.sena.evaluacion.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.repository.IProfesionalRepository;
import com.sena.evaluacion.repository.IUsuarioRepository;
import com.sena.evaluacion.service.ICitaService;
import com.sena.evaluacion.service.IProfesionalService;
import com.sena.evaluacion.service.IServicioService;
import com.sena.evaluacion.service.IUsuarioService;
import jakarta.servlet.http.HttpSession;

@Controller
public class Profesionalcontroller {

	

	@Autowired
	private IProfesionalRepository profesionalRepository;

	@Autowired
	private IProfesionalService profesionalService;
	
	@Autowired
	private IUsuarioService usuarioService;
	
	@Autowired
	private IServicioService servicioService;
	
	@Autowired
	private ICitaService citaService;
	
	@Autowired
	private IUsuarioRepository usuarioRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	




	@GetMapping("/profesional/profesional")
	public String profesionalIndex(HttpSession session, Model model) {
	    if (session.getAttribute("userType") == null || !"profesional".equals(session.getAttribute("userType"))) {
	        return "redirect:/login/login";
	    }
	    
	    Usuario usuario = (Usuario) session.getAttribute("usuario");
	    
	    // CARGAR PROFESIONAL DESDE BD
	    List<Profesional> profesionales = profesionalRepository.findByUsuarioId(usuario.getId());
	    if (profesionales.isEmpty()) {
	        return "redirect:/login/login";
	    }
	    Profesional profesional = profesionales.get(0);
	    
	    model.addAttribute("usuario", usuario);
	    model.addAttribute("profesional", profesional);
	    
	    System.out.println("✅ Datos cargados - Usuario: " + usuario.getNombre() + ", Profesional: " + profesional.getEspecialidad());
	    
	    // Obtener todos los servicios de la base de datos
        List<Servicio> servicios = servicioService.findAll();
        model.addAttribute("servicios", servicios);
        
        
     // 🔹 CARGAR CITAS DEL PROFESIONAL (NUEVO - usando el ID del profesional de la sesión)
        List<Cita> citasProfesional = citaService.findByProfesionalId(profesional.getId());
        System.out.println("📅 Citas encontradas para profesional " + profesional.getId() + ": " + citasProfesional.size());
        
        // Debug: mostrar info de cada cita
        for (Cita cita : citasProfesional) {
            System.out.println("📅 Cita ID: " + cita.getId() + 
                             ", Servicio: " + (cita.getServicio() != null ? cita.getServicio().getNombre() : "NULL") +
                             ", Paciente: " + (cita.getUsuario() != null ? cita.getUsuario().getNombre() : "NULL") +
                             ", Estado: " + cita.getEstado() +
                             ", Fecha: " + cita.getFechaHora());
        }
        
        model.addAttribute("citasProfesional", citasProfesional);
        
        long citasConfirmadas = citaService.countByProfesionalIdAndEstado(profesional.getId(), "confirmada");
        model.addAttribute("citasConfirmadas", citasConfirmadas);

        long totalUsuarios = usuarioRepository.count();
        long totalProfesionales = profesionalRepository.count();
        long pacientesRegistrados = totalUsuarios - totalProfesionales;
        model.addAttribute("pacientesRegistrados", pacientesRegistrados);
	    return "profesional/profesional";
	}
	
	
	@PostMapping("/profesional/actualizar-perfil")
	public String actualizarPerfilProfesional(
	        @RequestParam String nombre,
	        @RequestParam String email,
	        @RequestParam String telefono,
	        @RequestParam String especialidad,
	        @RequestParam String horario,
	        @RequestParam(required = false) String nuevaPassword,
	        @RequestParam(required = false) String confirmarPassword,
	        HttpSession session,
	        RedirectAttributes redirectAttributes) {

	    System.out.println("=== ACTUALIZANDO PERFIL PROFESIONAL ===");

	    try {
	        // Verificar que el usuario esté logueado
	        Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
	        if (usuarioSesion == null) {
	            redirectAttributes.addFlashAttribute("error", "Debe iniciar sesión primero");
	            return "redirect:/login/login";
	        }

	        Profesional profesionalSesion = (Profesional) session.getAttribute("profesional");

	        // Cargar datos actuales de la base de datos
	        Usuario usuarioExistente = usuarioService.findById(usuarioSesion.getId())
	                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
	        
	        Profesional profesionalExistente = profesionalService.findById(profesionalSesion.getId())
	                .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));

	        // Validación de email único
	        if (!email.equals(usuarioExistente.getEmail()) && usuarioService.existsByEmail(email)) {
	            redirectAttributes.addFlashAttribute("error", "El correo electrónico ya está en uso");
	            return "redirect:/profesional/profesional#settings";
	        }

	        // ✅ ACTUALIZAR CAMPOS BÁSICOS DEL USUARIO
	        usuarioExistente.setNombre(nombre);
	        usuarioExistente.settelefono(telefono);
	        usuarioExistente.setEmail(email);

	     // ✅ ACTUALIZAR CONTRASEÑA SI SE PROPORCIONÓ
	        if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {

	            // Validar que las contraseñas coincidan
	            if (!nuevaPassword.equals(confirmarPassword)) {
	                redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden");
	                return "redirect:/profesional/profesional#settings";
	            }

	            // Validar longitud mínima
	            if (nuevaPassword.length() < 4) {
	                redirectAttributes.addFlashAttribute("error", "La contraseña debe tener al menos 4 caracteres");
	                return "redirect:/profesional/profesional#settings";
	            }

	            // (Opcional) Verificar contraseña actual si tu formulario la pide
	            // if (!passwordEncoder.matches(passwordActual, usuarioExistente.getPassword())) {
	            //     redirectAttributes.addFlashAttribute("error", "La contraseña actual es incorrecta");
	            //     return "redirect:/profesional/profesional#settings";
	            // }

	            // Encriptar la nueva contraseña
	            String nuevaEncriptada = passwordEncoder.encode(nuevaPassword);
	            usuarioExistente.setPassword(nuevaEncriptada);

	            // Guardar cambios en base de datos
	            usuarioService.save(usuarioExistente);

	            System.out.println("✅ Contraseña actualizada (encriptada) para usuario ID: " + usuarioExistente.getId());
	        }


	        // ✅ ACTUALIZAR CAMPOS DEL PROFESIONAL
	        profesionalExistente.setEspecialidad(especialidad);
	        
	        // Convertir String a LocalDateTime
	        LocalDateTime horarioDateTime;
	        if (horario != null && !horario.trim().isEmpty()) {
	            try {
	                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
	                horarioDateTime = LocalDateTime.parse(horario, formatter);
	                System.out.println("Horario convertido: " + horarioDateTime);
	            } catch (Exception e) {
	                System.err.println("Error convirtiendo horario, usando horario actual: " + e.getMessage());
	                horarioDateTime = LocalDateTime.now();
	            }
	        } else {
	            horarioDateTime = LocalDateTime.now();
	        }
	        
	        profesionalExistente.setHorario_disponible(horarioDateTime);

	        // Guardar cambios
	        usuarioService.save(usuarioExistente);
	        profesionalService.save(profesionalExistente);

	        // Actualizar sesión
	        session.setAttribute("usuario", usuarioExistente);
	        session.setAttribute("profesional", profesionalExistente);
	        session.setAttribute("usuarioNombre", usuarioExistente.getNombre());

	        redirectAttributes.addFlashAttribute("success", "Perfil actualizado exitosamente");
	        System.out.println("=== PERFIL ACTUALIZADO EXITOSAMENTE ===");

	        return "redirect:/profesional/profesional#settings";

	    } catch (Exception e) {
	        System.err.println("=== ERROR ACTUALIZANDO PERFIL PROFESIONAL ===");
	        e.printStackTrace();
	        redirectAttributes.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
	        return "redirect:/profesional/profesional#settings";
	    }
	}
	
	@PostMapping("/profesional/eliminar-cuenta")
	public String eliminarCuenta(HttpSession session, RedirectAttributes redirectAttributes) {
	    Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
	    if (usuarioSesion == null) {
	        redirectAttributes.addFlashAttribute("error", "Debe iniciar sesión para eliminar la cuenta.");
	        return "redirect:/login/login";
	    }

	    try {
	        // Verificar que el usuario existe antes de eliminar
	        Optional<Usuario> usuarioExistente = usuarioService.findById(usuarioSesion.getId());
	        if (usuarioExistente.isPresent()) {
	            
	            // Primero eliminar el registro de profesional (si existe)
	            Optional<Profesional> profesionalOpt = profesionalService.findByUsuarioId(usuarioSesion.getId());
	            if (profesionalOpt.isPresent()) {
	                Profesional profesional = profesionalOpt.get();
	                profesionalService.deleteById(profesional.getId());
	                System.out.println("✅ Registro profesional eliminado - ID: " + profesional.getId());
	            }
	            
	            // Luego eliminar el usuario
	            usuarioService.deleteById(usuarioSesion.getId());
	            
	            // Invalidar la sesión
	            session.invalidate();
	            
	            System.out.println("✅ Cuenta de profesional eliminada - Usuario ID: " + usuarioSesion.getId());
	            redirectAttributes.addFlashAttribute("success", "Cuenta eliminada exitosamente.");
	            return "redirect:/login/login";
	        } else {
	            redirectAttributes.addFlashAttribute("error", "Usuario no encontrado.");
	            return "redirect:/profesional/profesional";
	        }
	        
	    } catch (Exception e) {
	        System.err.println("💥 Error al eliminar cuenta de profesional: " + e.getMessage());
	        redirectAttributes.addFlashAttribute("error", "Error al eliminar la cuenta: " + e.getMessage());
	        return "redirect:/profesional/profesional";
	    }
	}
	
}