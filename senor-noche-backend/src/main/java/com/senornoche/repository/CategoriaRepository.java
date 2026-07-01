package com.senornoche.repository;

import com.senornoche.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    // Este es el método que llama tu CategoriaController
    List<Categoria> findByActivoTrueOrderByNombre();
}