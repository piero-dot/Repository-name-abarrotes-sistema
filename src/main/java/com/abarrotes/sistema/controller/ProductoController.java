package com.abarrotes.sistema.controller;

import com.abarrotes.sistema.model.Categoria;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.repository.CategoriaRepository;
import com.abarrotes.sistema.repository.ProductoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProductoController {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoController(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping("/productos")
    public String listarProductos(Model model) {
        model.addAttribute("productos", productoRepository.findByActivo(1));
        return "productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProducto(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "producto-form";
    }

    @GetMapping("/productos/editar/{id}")
    public String editarProducto(@PathVariable Integer id, Model model) {
        Producto producto = productoRepository.findById(id).orElseThrow();
        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "producto-form";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
                                  @RequestParam("categoriaId") Integer categoriaId) {

        Categoria categoria = categoriaRepository.findById(categoriaId).orElse(null);
        producto.setCategoria(categoria);
        producto.setActivo(1);

        productoRepository.save(producto);

        return "redirect:/productos";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable Integer id) {
        Producto producto = productoRepository.findById(id).orElseThrow();
        producto.setActivo(0);
        productoRepository.save(producto);

        return "redirect:/productos";
    }
}