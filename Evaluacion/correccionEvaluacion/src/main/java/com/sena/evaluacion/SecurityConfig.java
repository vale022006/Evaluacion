package com.sena.evaluacion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

	// ✅ Bean para encriptar contraseñas
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// ✅ Desactivar login de Spring Security y permitir acceso libre
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()) // Desactiva CSRF (útil para pruebas locales)
				.authorizeHttpRequests(auth -> auth.anyRequest().permitAll() // Permite acceso a todas las rutas
				).formLogin(form -> form.disable()) // 🚫 Desactiva el login por defecto
				.httpBasic(basic -> basic.disable()) // 🚫 Desactiva el basic auth (popup del navegador)
				.logout(logout -> logout // ✅ AGREGAR ESTA CONFIGURACIÓN
						.logoutUrl("/logout") // La URL que procesará el logout
						.logoutSuccessUrl("/?logout=true") // A dónde redirigir después del logout
						.invalidateHttpSession(true) // Invalidar la sesión
						.deleteCookies("JSESSIONID") // Eliminar cookies de sesión
						.permitAll() // Permitir acceso a todos
				);

		return http.build();
	}
}
