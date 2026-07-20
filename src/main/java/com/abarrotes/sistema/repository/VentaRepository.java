package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.Venta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {
    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    @Query("select distinct v from Venta v order by v.fecha desc")
    List<Venta> buscarTodasConDetalles();

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    @Query("select distinct v from Venta v where v.fecha between :desde and :hasta order by v.fecha desc")
    List<Venta> buscarPorFechasConDetalles(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
