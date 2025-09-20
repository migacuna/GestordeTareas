package com.example.gestorTareas.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gestorTareas.modelo.ERole;
import com.example.gestorTareas.modelo.Rol;

@Repository
public interface RolRepositorio extends JpaRepository<Rol, Long>{

	Optional<Rol> findByName(ERole name);
	
}
