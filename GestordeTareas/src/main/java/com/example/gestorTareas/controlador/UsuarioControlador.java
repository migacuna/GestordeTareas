package com.example.gestorTareas.controlador;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.gestorTareas.DTO.UsuarioDto;
import com.example.gestorTareas.modelo.Usuario;
import com.example.gestorTareas.servicio.UsuarioServicioImpl;

import jakarta.validation.Valid;


@Controller
@RequestMapping("/user")
public class UsuarioControlador {

	private UsuarioServicioImpl usuarioServicioImpl;

    public void LoginControlador(UsuarioServicioImpl usuarioServicioImpl) {
        this.usuarioServicioImpl = usuarioServicioImpl;
    }

	@GetMapping("/user/{username}")
	public Usuario buscarPorNombre(@PathVariable String username) {
		return usuarioServicioImpl.findByUsername(username)
				.orElseThrow(() -> new ResponseStatusException(
	                    HttpStatus.NOT_FOUND, "Usuario no encontrado con nombre de usuario: " + username
	                ));
	}
	
	@PostMapping("/registrar") // Mapea las solicitudes POST a /user/registrar
    public ResponseEntity<Usuario> registrarUsuario(@Valid @RequestBody UsuarioDto usuarioDto) {
        try {
            // Llama al servicio con los datos del DTO.
            // Asignacion de rol por defecto
            Usuario nuevoUsuario = usuarioServicioImpl.registerNewUser(
            		usuarioDto.getUsername(),
            		usuarioDto.getPassword(),
                "ROLE_USER" // <-- Asignamos el rol "ROLE_USER" por defecto
            );
            return new ResponseEntity<>(nuevoUsuario, HttpStatus.CREATED); // Devuelve 201 Created (creado con éxito)
        } catch (RuntimeException e) {
            // Si el servicio lanza una excepción (ej. el usuario ya existe),
            // la convertimos en una respuesta HTTP 409 Conflict.
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }
	
	@GetMapping("/{username}") // Mapea las solicitudes GET a /usuarios/{username}
    public Usuario findByUsername(@PathVariable String username) {
        return usuarioServicioImpl.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Usuario no encontrado con nombre de usuario: " + username
                ));
    }
	
	@GetMapping // Mapea las solicitudes GET a /usuarios
    @PreAuthorize("hasRole('ADMIN')") // Solo usuarios con rol ADMIN pueden acceder
    public List<Usuario> mostrarTodosLosUsuarios() {
        return usuarioServicioImpl.findAllUsers(); // Necesitarás añadir este método en tu UsuarioServicio
    }
	
	@PutMapping("/{id}") // Mapea las solicitudes PUT a /usuarios/{id}
    @PreAuthorize("hasRole('ADMIN') or principal.username == @usuarioServicio.findById(#id).get().username") // Solo ADMIN o el propio usuario puede modificar su perfil
    public ResponseEntity<Usuario> modificarUsuario(@PathVariable Long id, @RequestBody Usuario usuarioActualizado) {
        try {
            // Asegúrate de que el ID del path sea el que se usa para la actualización
            Usuario usuarioModificado = usuarioServicioImpl.updateUser(id, usuarioActualizado);
            return new ResponseEntity<>(usuarioModificado, HttpStatus.OK);
        } catch (ResponseStatusException e) {
            throw e; // Relanza la excepción si es una ResponseStatusException (ej. Not Found)
        } catch (Exception e) {
            // Para otros errores no controlados específicamente
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al actualizar el usuario", e);
        }
    }
	
	@DeleteMapping("/{id}") // Mapea las solicitudes DELETE a /usuarios/{id}
    @PreAuthorize("hasRole('ADMIN')") // Solo usuarios con rol ADMIN pueden eliminar
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        try {
            usuarioServicioImpl.deleteUser(id); // Necesitarás añadir este método en tu UsuarioServicio
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // Devuelve 204 No Content (eliminado con éxito)
        } catch (ResponseStatusException e) {
            throw e; // Relanza la excepción si es una ResponseStatusException (ej. Not Found)
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al eliminar el usuario", e);
        }
    }
	
	
	
}
