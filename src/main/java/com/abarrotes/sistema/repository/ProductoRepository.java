package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByActivoOrderByNombreAsc(Integer activo);
    List<Producto> findByActivoAndNombreContainingIgnoreCaseOrderByNombreAsc(Integer activo, String nombre);
    List<Producto> findByActivoAndCategoria_IdCategoriaOrderByNombreAsc(Integer activo, Integer categoriaId);
    List<Producto> findByActivoAndNombreContainingIgnoreCaseAndCategoria_IdCategoriaOrderByNombreAsc(Integer activo, String nombre, Integer categoriaId);
    Optional<Producto> findByIdProductoAndActivo(Integer idProducto, Integer activo);
    Optional<Producto> findByNombreIgnoreCase(String nombre);
}
