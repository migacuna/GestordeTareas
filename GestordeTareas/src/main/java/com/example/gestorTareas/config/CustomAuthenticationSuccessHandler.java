package com.example.gestorTareas.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component // Marca la clase como un componente de Spring para que pueda ser inyectada
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler{

	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        // Verifica si el usuario autenticado tiene el rol "ADMIN"
        boolean isAdmin = authorities.stream()
                                     .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            // Si es un administrador, redirige a la página de administración de usuarios
            response.sendRedirect("/admin/users");
        } else {
            // Si no es administrador (asumiendo que es un ROLE_USER o cualquier otro), redirige a la página de tareas
            response.sendRedirect("/tarea");
        }
    }
}