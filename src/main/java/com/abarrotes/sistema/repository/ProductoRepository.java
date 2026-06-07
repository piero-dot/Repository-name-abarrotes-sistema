package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByActivo(Integer activo);
}