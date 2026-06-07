package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class InicioController {

    private final ProductoRepository productoRepository;

    public InicioController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @GetMapping("/")
    public String inicio(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (usuario == null) {
            return "redirect:/login";
        }

        List<Producto> productos = productoRepository.findByActivo(1);

        long productosCriticos = productos.stream()
                .filter(p -> p.getStockActual() <= p.getStockMinimo())
                .count();

        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("productosCriticos", productosCriticos);
        model.addAttribute("usuario", usuario);

        return "index";
    }
}