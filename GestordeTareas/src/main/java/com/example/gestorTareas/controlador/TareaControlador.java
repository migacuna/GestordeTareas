package com.example.gestorTareas.controlador;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.gestorTareas.modelo.Tarea;
import com.example.gestorTareas.modelo.Usuario;
import com.example.gestorTareas.servicio.CategoriaServicio;
import com.example.gestorTareas.servicio.TareaServicio;
import com.example.gestorTareas.servicio.UsuarioServicioImpl;


@Controller
@RequestMapping("/tarea")
public class TareaControlador {

	private final TareaServicio tareaServicio;
	private final UsuarioServicioImpl usuarioServicioImpl;
	private final CategoriaServicio categoriaServicio;

	public TareaControlador(TareaServicio tareaServicio, UsuarioServicioImpl usuarioServicioImpl, CategoriaServicio categoriaServicio) {
	        this.tareaServicio = tareaServicio;
	        this.usuarioServicioImpl = usuarioServicioImpl;
	        this.categoriaServicio = categoriaServicio;
	}

	    @GetMapping
	    public String listarTareas(Model model, @AuthenticationPrincipal UserDetails userDetails) {
	        Usuario usuarioActual = usuarioServicioImpl.findByUsername(userDetails.getUsername())
	                .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado."));
	        model.addAttribute("username", usuarioActual.getUsername());  // Agrega el nombre del usuario al modelo
	        model.addAttribute("tareas", tareaServicio.getTasksByUser(usuarioActual));
	     // Obtiene todas las categorías usando el nuevo servicio y las agrega al modelo
	        model.addAttribute("allCategorias", categoriaServicio.findAll());
	        model.addAttribute("newTask", new Tarea()); // Para el formulario de añadir tarea
	        return "tarea"; // Se refiere a src/main/resources/templates/tasks.html
	    }

	    @PostMapping
	    public String agregarTarea(@RequestParam String titulo,
	                          @RequestParam String descripcion,
	                          @RequestParam(required = false) String dueDate,
	                          @RequestParam(required = false) String categoria,
	                          @AuthenticationPrincipal UserDetails userDetails) {
	        Usuario usuarioActual = usuarioServicioImpl.findByUsername(userDetails.getUsername())
	                .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado."));

	        LocalDate parsedDueDate = (dueDate != null && !dueDate.isEmpty()) ? LocalDate.parse(dueDate) : null;
	        
	        //Crea un Set con el nombre de la categoría para pasarlo al servicio
	        Set<String> categorias = Collections.singleton(categoria);
	        
	        //Set<String> categoryNames = (categorias != null && !categorias.isEmpty()) ?
	        //                             Arrays.stream(categorias.split(",")).map(String::trim).collect(Collectors.toSet()) : new HashSet<>();

	        tareaServicio.crearTarea(titulo, descripcion, parsedDueDate, usuarioActual, categorias);
	        return "redirect:/tarea";
	    }

	    @GetMapping("/edit/{id}")
	    public String showEditTaskForm(@PathVariable Long id, Model model) {
	        Tarea tarea = tareaServicio.getTaskById(id)
	                .orElseThrow(() -> new RuntimeException("Tarea no encontrada con ID: " + id));
	        model.addAttribute("tarea", tarea);
	        model.addAttribute("currentCategories", String.join(", ", tarea.getCategorias().stream().map(c -> c.getName()).collect(Collectors.toSet())));
	        return "editarTarea"; // Se refiere a src/main/resources/templates/edit-task.html
	    }

	    @PostMapping("/update/{id}")
	    public String updateTask(@PathVariable Long id,
	                             @RequestParam String titulo,
	                             @RequestParam String descripcion,
	                             @RequestParam(required = false) String dueDate,
	                             @RequestParam(required = false) Boolean completada,
	                             @RequestParam(required = false) String categorias) {
	        LocalDate parsedDueDate = (dueDate != null && !dueDate.isEmpty()) ? LocalDate.parse(dueDate) : null;
	        Set<String> categoryNames = (categorias != null && !categorias.isEmpty()) ?
	                                     Arrays.stream(categorias.split(",")).map(String::trim).collect(Collectors.toSet()) : new HashSet<>();

	        tareaServicio.modificarTarea(id, titulo, descripcion, parsedDueDate, completada, categoryNames);
	        return "redirect:/tarea";
	    }

	    @GetMapping("/delete/{id}")
	    public String deleteTask(@PathVariable Long id) {
	        tareaServicio.borrarTarea(id);
	        return "redirect:/tarea";
	    }
	
}
