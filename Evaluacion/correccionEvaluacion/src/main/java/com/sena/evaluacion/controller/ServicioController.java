package com.sena.evaluacion.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.sena.evaluacion.model.Cita;
import com.sena.evaluacion.model.Profesional;
import com.sena.evaluacion.model.Servicio;
import com.sena.evaluacion.model.Usuario;
import com.sena.evaluacion.repository.IProfesionalRepository;
import com.sena.evaluacion.service.ICitaService;
import com.sena.evaluacion.service.IServicioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class ServicioController {
	@Autowired
	private IProfesionalRepository profesionalRepository;

	@Autowired
	private IServicioService servicioService;

	@Autowired
	private ICitaService citaService;

	// Método para confirmar cita
	@PostMapping("/profesional/confirmar-cita")
	public String confirmarCita(@RequestParam Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
		try {
			System.out.println("✅ Confirmando cita ID: " + id);

			// Obtener profesional de la sesión
			Usuario usuario = (Usuario) session.getAttribute("usuario");
			List<Profesional> profesionales = profesionalRepository.findByUsuarioId(usuario.getId());

			if (profesionales.isEmpty()) {
				redirectAttributes.addFlashAttribute("error", "Profesional no encontrado");
				return "redirect:/profesional/profesional";
			}

			Profesional profesional = profesionales.get(0);

			Optional<Cita> citaOpt = citaService.findById(id);
			if (citaOpt.isPresent() && citaOpt.get().getProfesional().getId().equals(profesional.getId())) {
				Cita cita = citaOpt.get();

				// Solo se puede confirmar si está pendiente
				if ("pendiente".equals(cita.getEstado())) {
					cita.setEstado("confirmada");
					citaService.save(cita);

					System.out.println("✅ Cita confirmada - ID: " + id);
					redirectAttributes.addFlashAttribute("success", "Cita confirmada correctamente");
				} else {
					redirectAttributes.addFlashAttribute("error", "La cita no está pendiente");
				}
			} else {
				redirectAttributes.addFlashAttribute("error", "No se puede confirmar la cita");
			}
		} catch (Exception e) {
			System.out.println("❌ Error al confirmar cita: " + e.getMessage());
			redirectAttributes.addFlashAttribute("error", "Error al confirmar la cita: " + e.getMessage());
		}
		return "redirect:/profesional/profesional";
	}

	// Método para cancelar cita
	@PostMapping("/profesional/cancelar-cita")
	public String cancelarCita(@RequestParam Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
		try {
			System.out.println("❌ Cancelando cita ID: " + id);

			// Obtener profesional de la sesión
			Usuario usuario = (Usuario) session.getAttribute("usuario");
			List<Profesional> profesionales = profesionalRepository.findByUsuarioId(usuario.getId());

			if (profesionales.isEmpty()) {
				redirectAttributes.addFlashAttribute("error", "Profesional no encontrado");
				return "redirect:/profesional/profesional";
			}

			Profesional profesional = profesionales.get(0);

			Optional<Cita> citaOpt = citaService.findById(id);
			if (citaOpt.isPresent() && citaOpt.get().getProfesional().getId().equals(profesional.getId())) {
				Cita cita = citaOpt.get();

				// Solo se puede cancelar si está pendiente
				if ("pendiente".equals(cita.getEstado())) {
					cita.setEstado("cancelada");
					citaService.save(cita);

					System.out.println("✅ Cita cancelada - ID: " + id);
					redirectAttributes.addFlashAttribute("success", "Cita cancelada correctamente");
				} else {
					redirectAttributes.addFlashAttribute("error", "La cita no está pendiente");
				}
			} else {
				redirectAttributes.addFlashAttribute("error", "No se puede cancelar la cita");
			}
		} catch (Exception e) {
			System.out.println("❌ Error al cancelar cita: " + e.getMessage());
			redirectAttributes.addFlashAttribute("error", "Error al cancelar la cita: " + e.getMessage());
		}
		return "redirect:/profesional/profesional";
	}

	/// USA ESTE MÉTODO QUE YA TE FUNCIONÓ, pero expandido para editar también
	@PostMapping("/profesional/agregar-servicio")
	public String agregarServicio(@RequestParam(required = false) Integer id, // Agregado: optional para edición
			@RequestParam String nombre, @RequestParam String descripcion, @RequestParam String duracion,
			@RequestParam Double precio, RedirectAttributes redirectAttributes) {

		System.out.println("✅ MÉTODO agregarServicio - ID: " + id);

		try {
			Servicio servicio = new Servicio();
			servicio.setNombre(nombre);
			servicio.setDescripcion(descripcion);
			servicio.setDuracion(duracion);
			servicio.setPrecio(precio);

			if (id != null && id > 0) {
				// MODO EDICIÓN
				servicio.setId(id);
				servicioService.update(id, servicio);
				redirectAttributes.addFlashAttribute("success", "Servicio actualizado correctamente");
			} else {
				// MODO CREACIÓN
				servicioService.save(servicio);
				redirectAttributes.addFlashAttribute("success", "Servicio agregado correctamente");
			}

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
		}

		return "redirect:/profesional/profesional";
	}

	// Método TEMPORAL para debug - agrégalo junto a tus otros métodos
	@PostMapping("/profesional/eliminar-servicio")
	public String eliminarServicio(@RequestParam(required = false) Integer id, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {

		System.out.println("🎯 === MÉTODO ELIMINAR LLAMADO ===");
		System.out.println("🎯 ID recibido: " + id);
		System.out.println("🎯 Headers: " + request.getHeader("Content-Type"));

		// Debug de todos los parámetros recibidos
		Map<String, String[]> params = request.getParameterMap();
		System.out.println("🎯 Parámetros recibidos:");
		for (String key : params.keySet()) {
			System.out.println("🎯   " + key + ": " + Arrays.toString(params.get(key)));
		}

		if (id == null) {
			System.out.println("❌ ID ES NULL - no se puede eliminar");
			redirectAttributes.addFlashAttribute("error", "ID no recibido");
			return "redirect:/profesional/profesional";
		}

		try {
			System.out.println("🎯 Intentando eliminar servicio ID: " + id);
			servicioService.deleteById(id);
			System.out.println("✅ ELIMINACIÓN EXITOSA");
			redirectAttributes.addFlashAttribute("success", "Servicio eliminado correctamente");
		} catch (Exception e) {
			System.out.println("❌ ERROR: " + e.getMessage());
			redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
		}

		return "redirect:/profesional/profesional";
	}
}
