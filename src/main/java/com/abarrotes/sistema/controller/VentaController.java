package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.DetalleVenta;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.repository.DetalleVentaRepository;
import com.abarrotes.sistema.repository.ProductoRepository;
import com.abarrotes.sistema.repository.UsuarioRepository;
import com.abarrotes.sistema.repository.VentaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
public class VentaController {

    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final UsuarioRepository usuarioRepository;

    public VentaController(ProductoRepository productoRepository,
                           VentaRepository ventaRepository,
                           DetalleVentaRepository detalleVentaRepository,
                           UsuarioRepository usuarioRepository) {
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/ventas")
    public String ventas(Model model) {
        model.addAttribute("productos", productoRepository.findByActivo(1));
        model.addAttribute("ventas", ventaRepository.findAllByOrderByFechaDesc());
        return "ventas";
    }

    @PostMapping("/ventas/guardar")
    public String guardarVenta(@RequestParam("productoId") Integer productoId,
                               @RequestParam("cantidad") Integer cantidad,
                               RedirectAttributes redirectAttributes) {

        Producto producto = productoRepository.findById(productoId).orElseThrow();

        if (cantidad <= 0) {
            redirectAttributes.addFlashAttribute("error", "La cantidad debe ser mayor a cero.");
            return "redirect:/ventas";
        }

        if (producto.getStockActual() < cantidad) {
            redirectAttributes.addFlashAttribute("error", "Stock insuficiente para realizar la venta.");
            return "redirect:/ventas";
        }

        Usuario usuario = usuarioRepository.findById(1).orElseThrow();

        BigDecimal precioUnitario = producto.getPrecioVenta();
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));

        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setTotalVenta(subtotal);
        venta.setUsuario(usuario);
        ventaRepository.save(venta);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.setSubtotal(subtotal);
        detalleVentaRepository.save(detalle);

        producto.setStockActual(producto.getStockActual() - cantidad);
        productoRepository.save(producto);

        redirectAttributes.addFlashAttribute("exito", "Venta registrada correctamente.");
        return "redirect:/ventas";
    }
}