package com.example.gestorTareas.servicio;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.gestorTareas.modelo.Categoria;
import com.example.gestorTareas.repositorio.CategoriaRepositorio;

@Service
public class CategoriaServicio {
	
	private final CategoriaRepositorio categoriaRepositorio;

    @Autowired
    public CategoriaServicio(CategoriaRepositorio categoriaRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
    }

    public List<Categoria> findAll() {
        return categoriaRepositorio.findAll();
    }
    
    public Optional<Categoria> findByName(String name) {
        return categoriaRepositorio.findByName(name);
    }

}
