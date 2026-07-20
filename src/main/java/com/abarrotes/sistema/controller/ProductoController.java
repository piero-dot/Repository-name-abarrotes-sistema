package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.dto.ProductoForm;
import com.abarrotes.sistema.repository.CategoriaRepository;
import com.abarrotes.sistema.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductoController {
    private final ProductoService productoService;
    private final CategoriaRepository categoriaRepository;

    public ProductoController(ProductoService productoService, CategoriaRepository categoriaRepository) {
        this.productoService = productoService;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping("/productos")
    public String listarProductos(@RequestParam(required = false) String buscar,
                                  @RequestParam(required = false) Integer categoriaId,
                                  Model model) {
        model.addAttribute("productos", productoService.listarActivos(buscar, categoriaId));
        model.addAttribute("categorias", categoriaRepository.findAllByOrderByNombreAsc());
        model.addAttribute("buscar", buscar == null ? "" : buscar);
        model.addAttribute("categoriaId", categoriaId);
        return "productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProducto(Model model) {
        model.addAttribute("productoForm", new ProductoForm());
        cargarCategorias(model);
        return "producto-form";
    }

    @GetMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable Integer id, Model model) {
        model.addAttribute("productoForm", productoService.obtenerFormulario(id));
        cargarCategorias(model);
        return "producto-form";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@Valid @ModelAttribute("productoForm") ProductoForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            cargarCategorias(model);
            return "producto-form";
        }
        try {
            productoService.guardar(form);
            redirectAttributes.addFlashAttribute("exito", "Producto guardado correctamente");
            return "redirect:/productos";
        } catch (IllegalArgumentException e) {
            bindingResult.reject("producto", e.getMessage());
            cargarCategorias(model);
            return "producto-form";
        }
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            productoService.desactivar(id);
            redirectAttributes.addFlashAttribute("exito", "Producto desactivado correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    private void cargarCategorias(Model model) {
        model.addAttribute("categorias", categoriaRepository.findAllByOrderByNombreAsc());
    }
}
