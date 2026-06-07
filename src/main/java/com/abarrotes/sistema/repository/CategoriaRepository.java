package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}