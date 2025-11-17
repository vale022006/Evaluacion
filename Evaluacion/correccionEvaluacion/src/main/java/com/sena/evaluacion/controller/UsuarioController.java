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
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.repository.IUsuarioRepository;
import com.sena.evaluacion.service.ICitaService;
import com.sena.evaluacion.service.IProfesionalService;
import com.sena.evaluacion.service.IServicioService;
import com.sena.evaluacion.service.IUsuarioService;
import jakarta.servlet.http.HttpSession;

@Controller
public class UsuarioController {
    
    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IProfesionalService profesionalService;
    
    @Autowired
    private IUsuarioRepository usuarioRepository;
    
    @Autowired
    private IServicioService servicioService;
    
    @Autowired
    private ICitaService citaService;
    
   
    
    @Autowired
    private PasswordEncoder passwordEncoder;


    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        System.out.println("🔓 Ejecutando método logout personalizado...");
        try {
            session.invalidate();
            System.out.println("✅ Sesión cerrada correctamente");
            redirectAttributes.addFlashAttribute("success", "Sesión cerrada correctamente");
        } catch (Exception e) {
            System.out.println("❌ Error al cerrar sesión: " + e.getMessage());
        }
        return "redirect:/";
    }
    
    @GetMapping("/")
    public String Index(Model model) {
    	  // Obtener todos los servicios de la base de datos
        List<Servicio> servicios = servicioService.findAll();
        model.addAttribute("servicios", servicios);
        return "index";
    }
  

    @GetMapping("/login/login")
    public String showLoginPage() {
        return "login/login";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String telefono,
            @RequestParam String userType,
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String schedule,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        System.out.println("=== MÉTODO REGISTER LLAMADO ===");
        System.out.println("Nombre: " + nombre);
        System.out.println("Email: " + email);
        System.out.println("Teléfono: " + telefono);
        System.out.println("Tipo: " + userType);

        try {
            // Validación de contraseñas
            if (!password.equals(confirmPassword)) {
                System.out.println("ERROR: Contraseñas no coinciden");
                redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden");
                return "redirect:/login/login";

            }

            System.out.println("Verificando email...");
            // Validación de email existente
            boolean emailExiste = usuarioService.existsByEmail(email);
            System.out.println("Resultado verificación email: " + emailExiste);
            
            if (emailExiste) {
                System.out.println("ERROR: Email ya registrado");
                redirectAttributes.addFlashAttribute("error", "El email ya está registrado");
                return "redirect:/login/login";

            }

            System.out.println("Creando usuario...");
            // Crear y guardar usuario
            Usuario usuario = new Usuario();
            usuario.setNombre(nombre);
            usuario.setEmail(email);
         // ✅ Encriptar la contraseña antes de guardarla
            usuario.setPassword(passwordEncoder.encode(password));
            
            usuario.settelefono(telefono);
            usuario.setFecha_registro(LocalDateTime.now());

            System.out.println("Guardando usuario en BD...");
            Usuario usuarioGuardado = usuarioService.save(usuario);
            System.out.println("Usuario guardado ID: " + usuarioGuardado.getId());

            // Si es profesional
            if ("profesional".equals(userType)) {
                System.out.println("Registrando como profesional...");
                
                if (specialty == null || specialty.trim().isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "La especialidad es requerida para profesionales");
                    return "redirect:/login/login";

                }

                Profesional profesional = new Profesional();
                profesional.setEspecialidad(specialty);
                
                if (schedule != null && !schedule.trim().isEmpty()) {
                    try {
                        LocalDateTime horario = LocalDateTime.parse(schedule, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                        profesional.setHorario_disponible(horario);
                        System.out.println("Horario establecido: " + horario);
                    } catch (Exception e) {
                        System.err.println("Error en horario: " + e.getMessage());
                        redirectAttributes.addFlashAttribute("error", "Formato de horario inválido");
                        return "redirect:/login/login";

                    }
                } else {
                    profesional.setHorario_disponible(LocalDateTime.now());
                }
                
                profesional.setUsuario(usuarioGuardado);
                
                System.out.println("Guardando profesional en BD...");
                Profesional profesionalGuardado = profesionalService.save(profesional);
                System.out.println("Profesional guardado ID: " + profesionalGuardado.getId());
                
                redirectAttributes.addFlashAttribute("success", "Profesional registrado exitosamente");
            } else {
                System.out.println("Registrando como paciente...");
                redirectAttributes.addFlashAttribute("success", "Paciente registrado exitosamente");
            }

            System.out.println("=== REGISTRO COMPLETADO ===");
            return "redirect:/login/login";


        } catch (Exception e) {
            System.err.println("=== ERROR EN REGISTRO ===");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al registrar: " + e.getMessage());
            return "redirect:/login/login";

        }
    }
    
    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        System.out.println("=== INICIANDO LOGIN ===");
        System.out.println("Email: " + email);
        System.out.println("Password: " + password);

        try {
            // Buscar usuario por email
            Optional<Usuario> usuarioOpt = usuarioService.findByEmail(email);
            
            if (!usuarioOpt.isPresent()) {
                System.out.println("Usuario no encontrado");
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
                return "redirect:/login/login";
            }

            Usuario usuario = usuarioOpt.get();
            System.out.println("Usuario encontrado: " + usuario.getNombre());

         // 🔐 Verificar contraseña encriptada
            if (!passwordEncoder.matches(password, usuario.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "Contraseña incorrecta");
                return "redirect:/login/login";
            }

            System.out.println("Login exitoso para: " + usuario.getNombre());

            // Verificar si es profesional o paciente
            Optional<Profesional> profesionalOpt = profesionalService.findByUsuarioId(usuario.getId());
            
            // Guardar usuario en sesión
            session.setAttribute("usuario", usuario);
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioNombre", usuario.getNombre());

            if (profesionalOpt.isPresent()) {
                // Es profesional
                Profesional profesional = profesionalOpt.get();
                session.setAttribute("profesional", profesional);
                session.setAttribute("profesionalId", profesional.getId());
                session.setAttribute("userType", "profesional");
                
                System.out.println("Redirigiendo a profesional/index");
                return "redirect:/profesional/profesional";
            } else {
                // Es paciente
                session.setAttribute("userType", "paciente");
                
                System.out.println("Redirigiendo a cliente/index");
                return "redirect:/cliente/cliente";
            }

        } catch (Exception e) {
            System.err.println("=== ERROR EN LOGIN ===");
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error en el login: " + e.getMessage());
            return "redirect:/login/login";
        }
    }
 


    @GetMapping("/cliente/cliente")
    public String clienteIndex(HttpSession session, Model model) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");


    	
    	  // 🔹 Cargar servicios
        List<Servicio> servicios = servicioService.findAll();
        System.out.println("📋 Servicios encontrados: " + servicios.size());
        model.addAttribute("servicios", servicios);
        
        // 🔹 Cargar profesionales CON sus usuarios
        List<Profesional> profesionales = profesionalService.findAll();
        System.out.println("👨‍⚕️ Profesionales encontrados: " + profesionales.size());
        
        // Verificar que los profesionales tengan usuarios cargados
        for (Profesional profesional : profesionales) {
            System.out.println("👨‍⚕️ Profesional ID: " + profesional.getId() + 
                             ", Usuario: " + (profesional.getUsuario() != null ? 
                             profesional.getUsuario().getNombre() : "NULL"));
        }
        
        model.addAttribute("profesionales", profesionales);
        
        
        List<Cita> citas = citaService.findByUsuarioId(usuarioId);
        model.addAttribute("citas", citas);
        
        long citasConfirmadas = citaService.countByUsuarioIdAndEstado(usuarioId, "confirmada");
        long citasPendientes  = citaService.countByUsuarioIdAndEstado(usuarioId, "pendiente");
        long citasCanceladas  = citaService.countByUsuarioIdAndEstado(usuarioId, "cancelada");

        model.addAttribute("citasConfirmadas", citasConfirmadas);
        model.addAttribute("citasPendientes",  citasPendientes);
        model.addAttribute("citasCanceladas",  citasCanceladas);
    
        
        System.out.println("=== 🏠 CARGANDO PÁGINA CLIENTE ===");
        
        // Verificar sesión
        if (session.getAttribute("usuario") == null) {
            System.out.println("❌ No hay sesión - redirigiendo a login");
            return "redirect:/login/login";
        }
        
        try {
            Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
            System.out.println("🔍 Buscando usuario en BD: " + usuarioSesion.getId());
            
            // CARGAR DATOS DIRECTAMENTE DE BD
            Optional<Usuario> usuarioBDOpt = usuarioRepository.findById(usuarioSesion.getId());
            
            if (usuarioBDOpt.isPresent()) {
                Usuario usuarioBD = usuarioBDOpt.get();
                model.addAttribute("usuario", usuarioBD);
                
                // ACTUALIZAR SESIÓN CON DATOS FRESCOS
                session.setAttribute("usuario", usuarioBD);
                session.setAttribute("usuarioNombre", usuarioBD.getNombre());
                
                System.out.println("✅ Datos cargados:");
                System.out.println("✅ - Nombre: " + usuarioBD.getNombre());
                System.out.println("✅ - Email: " + usuarioBD.getEmail());
                System.out.println("✅ - Teléfono: " + usuarioBD.gettelefono());
                System.out.println("✅ - Fecha: " + usuarioBD.getFecha_registro());
            } else {
                model.addAttribute("usuario", usuarioSesion);
                System.out.println("⚠️ Usando datos de sesión (no se encontró en BD)");
            }
            
            System.out.println("✅ PÁGINA CARGADA EXITOSAMENTE");
          
            
            return "cliente/cliente";
            
        } catch (Exception e) {
            System.err.println("💥 ERROR: " + e.getMessage());
            return "redirect:/login/login";
        }
    }
    
    
    
    
  

	

	@PostMapping("/actualizar-perfil")
    public String actualizarPerfil(
            @ModelAttribute Usuario usuarioForm,
            @RequestParam(required = false) String nuevaPassword,
            @RequestParam(required = false) String confirmarPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
        if (usuarioSesion == null) {
            redirectAttributes.addFlashAttribute("error", "Debe iniciar sesión para actualizar el perfil.");
            return "redirect:/login/login";
        }

        try {
            Usuario usuarioExistente = usuarioRepository.findById(usuarioSesion.getId())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Validación de email único
            if (!usuarioForm.getEmail().equals(usuarioExistente.getEmail()) && 
                usuarioRepository.existsByEmail(usuarioForm.getEmail())) {
                redirectAttributes.addFlashAttribute("error", "El correo electrónico ya está en uso.");
                return "redirect:/cliente/cliente#settings";
            }

            // ✅ ACTUALIZAR CAMPOS BÁSICOS
            usuarioExistente.setNombre(usuarioForm.getNombre());
            usuarioExistente.settelefono(usuarioForm.gettelefono());
            usuarioExistente.setEmail(usuarioForm.getEmail());

         // ✅ ACTUALIZAR CONTRASEÑA SI SE PROPORCIONÓ
            if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {

                // Validar que las contraseñas coincidan
                if (!nuevaPassword.equals(confirmarPassword)) {
                    redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden.");
                    return "redirect:/cliente/cliente#settings";
                }

                // Validar longitud mínima
                if (nuevaPassword.length() < 4) {
                    redirectAttributes.addFlashAttribute("error", "La contraseña debe tener al menos 4 caracteres.");
                    return "redirect:/cliente/cliente#settings";
                }

                // (Opcional) Si pides la contraseña actual y quieres verificarla:
                // String actualPlain = passwordActualIngresadaPorUsuario;
                // if (!passwordEncoder.matches(actualPlain, usuarioExistente.getPassword())) {
                //     redirectAttributes.addFlashAttribute("error", "La contraseña actual es incorrecta.");
                //     return "redirect:/cliente/cliente#settings";
                // }

                // Encriptar la nueva contraseña y actualizar
                String nuevaEncriptada = passwordEncoder.encode(nuevaPassword);
                usuarioExistente.setPassword(nuevaEncriptada);

                // Guardar cambios en la BD (asegúrate de llamar a tu servicio/repo)
                usuarioService.save(usuarioExistente);

                System.out.println("✅ Contraseña actualizada para usuario ID: " + usuarioExistente.getId());
            }


            usuarioRepository.save(usuarioExistente);
            session.setAttribute("usuario", usuarioExistente);
            
            redirectAttributes.addFlashAttribute("success", "Perfil actualizado correctamente.");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el perfil: " + e.getMessage());
        }

        return "redirect:/cliente/cliente#settings";
    }


    @PostMapping("/eliminar-cuenta")
    public String eliminarCuenta(HttpSession session, RedirectAttributes redirectAttributes) {
        Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
        if (usuarioSesion == null) {
            redirectAttributes.addFlashAttribute("error", "Debe iniciar sesión para eliminar la cuenta.");
            return "redirect:/login/login";
        }

        try {
            // Verificar que el usuario existe antes de eliminar
            if (usuarioRepository.existsById(usuarioSesion.getId())) {
                usuarioRepository.deleteById(usuarioSesion.getId());
                
                // Invalidar la sesión
                session.invalidate();
                
                System.out.println("✅ Cuenta eliminada - ID: " + usuarioSesion.getId());
                redirectAttributes.addFlashAttribute("success", "Cuenta eliminada exitosamente.");
                return "redirect:/login/login";
            } else {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado.");
                return "redirect:/cliente/cliente";
            }
            
        } catch (Exception e) {
            System.err.println("💥 Error al eliminar cuenta: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la cuenta: " + e.getMessage());
            return "redirect:/cliente/cliente";
        }
    }
 
    
}