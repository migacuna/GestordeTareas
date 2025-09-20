package com.example.gestorTareas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.gestorTareas.modelo.Usuario;

@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long>{

	//metodo para buscar usuario por nombre
	Optional<Usuario> findByUsername(String username);

	Boolean existsByUsername(String username);
	
	// Consulta para cargar usuarios y sus roles en una sola operación
	@Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH u.tareas t")
    List<Usuario> findAllUsersWithRolesAndTasks();
}

