package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.repository.DetalleVentaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReporteService {
    private final ProductoService productoService;
    private final DetalleVentaRepository detalleVentaRepository;

    public ReporteService(ProductoService productoService, DetalleVentaRepository detalleVentaRepository) {
        this.productoService = productoService;
        this.detalleVentaRepository = detalleVentaRepository;
    }

    public List<Producto> inventario() {
        return productoService.listarActivos();
    }

    public BigDecimal valorInventario(List<Producto> productos) {
        return productos.stream().map(Producto::getValorizacion).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<ProductoVendido> productosMasVendidos() {
        List<ProductoVendido> resultado = new ArrayList<>();
        for (Object[] fila : detalleVentaRepository.obtenerProductosMasVendidos()) {
            resultado.add(new ProductoVendido((String) fila[0], ((Number) fila[1]).longValue()));
        }
        return resultado.stream().limit(10).toList();
    }

    public static class ProductoVendido {
        private final String nombre;
        private final long cantidad;

        public ProductoVendido(String nombre, long cantidad) {
            this.nombre = nombre;
            this.cantidad = cantidad;
        }

        public String getNombre() {
            return nombre;
        }

        public long getCantidad() {
            return cantidad;
        }
    }
}
