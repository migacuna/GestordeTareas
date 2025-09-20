package com.example.gestorTareas.controlador;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gestorTareas.DTO.UsuarioAdminDto;
import com.example.gestorTareas.modelo.ERole;
import com.example.gestorTareas.modelo.Usuario;
import com.example.gestorTareas.servicio.UsuarioServicioImpl;



@Controller
@RequestMapping("/admin/users") // La URL base para esta sección
@PreAuthorize("hasRole('ADMIN')") // Solo usuarios con el rol ADMIN pueden acceder a este controlador
public class AdminUsuarioControlador {

	@Autowired
	 private UsuarioServicioImpl usuarioServicioImpl;

	 @GetMapping
	 public String manageUsers(Model model) {
	     List<Usuario> usuarios = usuarioServicioImpl.findAllUsers();
	     
	     // Mapear Usuarios a DTOs para la vista
	     List<UsuarioAdminDto> userDTOs = usuarios.stream()
	         .map(usuario -> {
	             Set<String> roles = usuario.getRoles().stream()
	                 .map(rol -> rol.getName().name())
	                 .collect(Collectors.toSet());
	             long pendingTasks = usuarioServicioImpl.getPendingTasksCount(usuario);
	             return new UsuarioAdminDto(usuario.getId(), usuario.getUsername(),usuario.getPassword(),roles, pendingTasks);
	         })
	         .collect(Collectors.toList());

	     model.addAttribute("users", userDTOs);
	     // Puedes añadir un atributo para mostrar mensajes de éxito/error después de una redirección
	     return "admin/adminUser"; // Nombre del archivo HTML en src/main/resources/templates/admin/
	 }

	 @PostMapping("/create-admin") // Endpoint para crear un nuevo admin
	 public String createAdminUser(
	         @RequestParam String username,
	         @RequestParam String password,
	         @RequestParam String email,
	         RedirectAttributes redirectAttributes) { // Para pasar mensajes a la página después de la redirección

	     try {
	         // Llama al servicio para crear el usuario con rol ADMIN y USER
	         usuarioServicioImpl.registerNewUser(username, password, ERole.ROLE_ADMIN.name());
	         usuarioServicioImpl.addRoleToExistingUser(username, ERole.ROLE_USER); // Asegura que también tenga el rol USER
	         redirectAttributes.addFlashAttribute("message", "Administrador '" + username + "' creado con éxito.");
	         redirectAttributes.addFlashAttribute("messageType", "success");
	     } catch (RuntimeException e) {
	         redirectAttributes.addFlashAttribute("message", "Error al crear administrador: " + e.getMessage());
	         redirectAttributes.addFlashAttribute("messageType", "error");
	     }
	     return "redirect:/admin/users"; // Redirige de vuelta a la página de gestión de usuarios
	 }
	 
	 @PostMapping("/delete/{id}") // Handles the POST request to delete a user
	    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
	        try {
	            usuarioServicioImpl.deleteUserById(id);
	            redirectAttributes.addFlashAttribute("message", "Usuario eliminado con éxito.");
	            redirectAttributes.addFlashAttribute("messageType", "success");
	        } catch (Exception e) {
	            redirectAttributes.addFlashAttribute("message", "Error al eliminar el usuario.");
	            redirectAttributes.addFlashAttribute("messageType", "error");
	        }
	        // Redirect back to the user management page
	        return "redirect:/admin/users";
	    }
}







 