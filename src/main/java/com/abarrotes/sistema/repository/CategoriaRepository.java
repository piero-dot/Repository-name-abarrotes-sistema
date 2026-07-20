package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
    List<Categoria> findAllByOrderByNombreAsc();
}
