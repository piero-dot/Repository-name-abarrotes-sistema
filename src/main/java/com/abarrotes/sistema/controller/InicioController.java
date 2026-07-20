package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.service.ProductoService;
import com.abarrotes.sistema.service.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class InicioController {
    private final ProductoService productoService;
    private final VentaService ventaService;

    public InicioController(ProductoService productoService, VentaService ventaService) {
        this.productoService = productoService;
        this.ventaService = ventaService;
    }

    @GetMapping("/")
    public String inicio(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        List<Venta> ventasHoy = ventaService.listar(LocalDate.now(), LocalDate.now());
        model.addAttribute("totalProductos", productoService.listarActivos().size());
        model.addAttribute("productosCriticos", productoService.contarCriticos());
        model.addAttribute("ventasHoy", ventasHoy.size());
        model.addAttribute("totalHoy", ventaService.sumarVentas(ventasHoy));
        model.addAttribute("usuario", usuario);
        return "index";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
