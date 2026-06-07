package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.repository.ProductoRepository;
import com.abarrotes.sistema.repository.VentaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ReporteController {

    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;

    public ReporteController(ProductoRepository productoRepository, VentaRepository ventaRepository) {
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        List<Producto> productos = productoRepository.findByActivo(1);
        List<Venta> ventas = ventaRepository.findAllByOrderByFechaDesc();

        BigDecimal valorInventario = productos.stream()
                .map(p -> p.getPrecioVenta().multiply(BigDecimal.valueOf(p.getStockActual())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalVentas = ventas.stream()
                .map(Venta::getTotalVenta)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("productos", productos);
        model.addAttribute("ventas", ventas);
        model.addAttribute("valorInventario", valorInventario);
        model.addAttribute("totalVentas", totalVentas);

        return "reportes";
    }
}