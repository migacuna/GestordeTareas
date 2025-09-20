package com.example.gestorTareas.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.example.gestorTareas.modelo.Tarea;
import com.example.gestorTareas.modelo.Usuario;

@Repository
public interface TareaRepositorio extends JpaRepository<Tarea, Long>{
	
	List<Tarea> findByUsuario(Usuario usuario);
	
	//contador de tareas
	long countByUsuarioAndCompletadaFalse(Usuario usuario);
	
	//obtiene la lista completa de las tareas
    List<Tarea> findByCompletada(boolean completeda);
    
    // Consulta para cargar las tareas de un usuario, asegurando que sus categorías
 	// también se carguen en la misma operación.
 	@Query("SELECT t FROM Tarea t LEFT JOIN FETCH t.categorias WHERE t.usuario = :usuario")
     List<Tarea> findByUsuarioWithCategorias(@Param("usuario") Usuario usuario);
}
