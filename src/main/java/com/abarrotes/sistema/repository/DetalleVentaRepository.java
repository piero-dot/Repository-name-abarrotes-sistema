package com.abarrotes.sistema.repository;

import com.abarrotes.sistema.model.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {
    @Query("select d.producto.nombre, sum(d.cantidad) from DetalleVenta d group by d.producto.idProducto, d.producto.nombre order by sum(d.cantidad) desc")
    List<Object[]> obtenerProductosMasVendidos();
}
