package com.example.gestorTareas.servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Arrays;

import org.springframework.stereotype.Service;

import com.example.gestorTareas.modelo.Categoria;
import com.example.gestorTareas.modelo.Tarea;
import com.example.gestorTareas.modelo.Usuario;
import com.example.gestorTareas.repositorio.CategoriaRepositorio;
import com.example.gestorTareas.repositorio.TareaRepositorio;

import jakarta.transaction.Transactional;

@Service
public class TareaServicio {

	private final TareaRepositorio tareaRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    public TareaServicio(TareaRepositorio tareaRepositorio, CategoriaRepositorio categoriaRepositorio) {
        this.tareaRepositorio = tareaRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    public List<Tarea> getAllTarea() {
        return tareaRepositorio.findAll();
    }

    public Optional<Tarea> getTaskById(Long id) {
        return tareaRepositorio.findById(id);
    }

    @Transactional   // Garantiza que si la creación de categorías falla, la tarea no se guarda
    public Tarea crearTarea(String titulo, String descripcion, LocalDate dueDate, Usuario usuario, Set<String> categoriaNames) {
        Tarea tarea = new Tarea();
        tarea.setTitulo(titulo);
        tarea.setDescripcion(descripcion);
        tarea.setDueDate(dueDate);
        tarea.setUsuario(usuario);
        
        //busca una categoria, sino la encuentra la crea
        Set<Categoria> categorias = categoriaNames.stream()
                .map(name -> categoriaRepositorio.findByName(name).orElseGet(() -> {
                    Categoria newCategoria = new Categoria();
                    newCategoria.setName(name);
                    return categoriaRepositorio.save(newCategoria);
                }))
                .collect(Collectors.toSet());
        tarea.setCategorias(categorias); 
        
        return tareaRepositorio.save(tarea);
    }

    @Transactional
    public Tarea modificarTarea(Long id, String titulo, String descripcion, LocalDate dueDate, Boolean completada, Set<String> categoryNames) {
        Tarea existeTarea = tareaRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada con ID: " + id));

        existeTarea.setTitulo(titulo);
        existeTarea.setDescripcion(descripcion);
        existeTarea.setDueDate(dueDate);
        if (completada != null) {
        	existeTarea.setCompletada(completada);
        }

        Set<Categoria> categorias = categoryNames.stream()
                .map(name -> categoriaRepositorio.findByName(name).orElseGet(() -> {
                    Categoria newCategoria = new Categoria();
                    newCategoria.setName(name);
                    return categoriaRepositorio.save(newCategoria);
                }))
                .collect(Collectors.toSet());
        existeTarea.setCategorias(categorias);

        return tareaRepositorio.save(existeTarea);
    }

    public void borrarTarea(Long id) {
        tareaRepositorio.deleteById(id);
    }

    @Transactional // Es crucial que este método esté dentro de una transacción
    public List<Tarea> getTasksByUser(Usuario usuario) {
        // Usa el nuevo método optimizado
        return tareaRepositorio.findByUsuarioWithCategorias(usuario);
    }

}
