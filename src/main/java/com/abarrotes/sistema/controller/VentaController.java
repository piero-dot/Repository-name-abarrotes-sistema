package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.service.ProductoService;
import com.abarrotes.sistema.service.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class VentaController {
    private final ProductoService productoService;
    private final VentaService ventaService;

    public VentaController(ProductoService productoService, VentaService ventaService) {
        this.productoService = productoService;
        this.ventaService = ventaService;
    }

    @GetMapping("/ventas")
    public String ventas(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         Model model) {
        try {
            model.addAttribute("ventas", ventaService.listar(desde, hasta));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("ventas", ventaService.listar(null, null));
        }
        model.addAttribute("productos", productoService.listarActivos());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "ventas";
    }

    @PostMapping("/ventas/guardar")
    public String guardarVenta(@RequestParam("productoIds") List<Integer> productoIds,
                               @RequestParam("cantidades") List<Integer> cantidades,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
            ventaService.registrarVenta(productoIds, cantidades, usuario);
            redirectAttributes.addFlashAttribute("exito", "Venta registrada correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas";
    }
}
