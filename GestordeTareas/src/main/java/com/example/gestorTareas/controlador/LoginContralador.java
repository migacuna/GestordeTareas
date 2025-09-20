package com.example.gestorTareas.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.gestorTareas.servicio.UsuarioServicioImpl;

/*
 * LoginController actúa como el punto de entrada para que los usuarios interactúen con el sistema de seguridad de tu aplicación.
*/

@Controller
@RequestMapping("/")
public class LoginContralador {

		@Autowired
	    private UsuarioServicioImpl usuarioServicioImpl;

	    public void LoginControlador(UsuarioServicioImpl usuarioServicio) {
	        this.usuarioServicioImpl = usuarioServicioImpl;
	    }

	    /*
	     * Recibe una solicitud GET para la URL de login (ej. /login).
		 * Devuelve la vista HTML o el template que contiene el formulario donde el usuario ingresa su nombre de usuario y contraseña.
	     */
	    
	    @GetMapping("/login")
	    public String login() {
	        return "login"; // Refers to src/main/resources/templates/login.html
	    }

	    /*
	     * Recibe una solicitud POST con los datos de registro (nombre de usuario, contraseña).
		 * Llama al servicio de usuario (ej. UsuarioServicio) para crear una nueva cuenta de usuario en la base de datos.
		 * Devuelve una respuesta adecuada (éxito, conflicto si el usuario ya existe, etc.).
	     */
	    
	    @GetMapping("/registrar")
	    public String showRegistrationForm(Model model) {
	        model.addAttribute("message", "Registra un nuevo Usuario");
	        return "register"; // Refers to src/main/resources/templates/register.html
	    }

	    @PostMapping("/registrar")
	    public String registerUser(@RequestParam String username, @RequestParam String password, Model model) {
	        try {
	            usuarioServicioImpl.registerNewUser(username, password, "ROLE_USER");
	            return "redirect:/login?registered";
	        } catch (RuntimeException e) {
	            model.addAttribute("error", e.getMessage());
	            return "register";
	        }
	    }
	
}
