package com.example.gestorTareas.config;

import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.gestorTareas.repositorio.UsuarioRepositorio;
import com.example.gestorTareas.servicio.UsuarioServicioImpl;


@Configuration // 1. Indica que es una clase de configuración de Spring
@EnableWebSecurity // 2. Habilita las funcionalidades de seguridad web de Spring Security
@EnableMethodSecurity // Le dice a Spring Security que escanee tus beans de Spring (como tus controladores y servicios) en busca de anotaciones de seguridad a nivel de método (como @PreAuthorize, @PostAuthorize, @Secured, etc.) y aplique las reglas de autorización definidas en ellas.
public class SecurityConfig {

	private final UsuarioServicioImpl usuarioServicioImpl; // Or UsuarioServicio if you want to inject the interface
	private final CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
	

    public SecurityConfig(@Lazy UsuarioServicioImpl usuarioServicioImpl, CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler) {
        this.usuarioServicioImpl = usuarioServicioImpl;
        this.customAuthenticationSuccessHandler = customAuthenticationSuccessHandler;
    }
	
	@Bean // 4. Define el codificador de contraseñas
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean  // 5. Configura el proveedor de autenticación
    public DaoAuthenticationProvider authenticationProvider(UsuarioServicioImpl usuarioServicioImpl) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(usuarioServicioImpl); // Usa tu servicio de usuario
        authProvider.setPasswordEncoder(passwordEncoder());      // Usa tu codificador
        return authProvider;
    }
    
    @Bean // 6. Gestiona el proceso de autenticación
    AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean // 7. La cadena de filtros de seguridad (¡lo más importante!)
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            //.csrf(csrf -> csrf.disable()) // 7.1. Deshabilita la protección CSRF (para simplificar)
        	//.csrf(csrf -> csrf.ignoringRequestMatchers("/login")) // o simplemente no lo configures si no necesitas ignorar rutas específicas
            .authorizeHttpRequests(authorize -> authorize // 7.2. Reglas de autorización de URL
                .requestMatchers("/login", "/registrar", "/css/**", "/js/**").permitAll() // URLs permitidas para todos
                .requestMatchers("/admin/**").hasRole("ADMIN") // URLs solo para ADMIN
                .anyRequest().authenticated() // Todas las demás requieren autenticación
            )
            .formLogin(form -> form // 7.3. Configuración del formulario de login
                .loginPage("/login") // Página de login personalizada
                .successHandler(customAuthenticationSuccessHandler) // Redirección al éxito
                .permitAll() // Permitir acceso a la página de login
            )
            .logout(logout -> logout // 7.4. Configuración del logout
                .logoutUrl("/logout") // URL para cerrar sesión
                .logoutSuccessUrl("/login?logout") // Redirección al cerrar sesión
                .permitAll() // Permitir acceso a la URL de logout
            );

        return http.build(); // Construye y devuelve la cadena de filtros
    }
}
