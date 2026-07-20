package com.abarrotes.sistema.service;

import com.abarrotes.sistema.dto.ProductoForm;
import com.abarrotes.sistema.model.Categoria;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.repository.CategoriaRepository;
import com.abarrotes.sistema.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {
    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Producto> listarActivos(String buscar, Integer categoriaId) {
        String texto = buscar == null ? "" : buscar.trim();
        if (!texto.isBlank() && categoriaId != null) {
            return productoRepository.findByActivoAndNombreContainingIgnoreCaseAndCategoria_IdCategoriaOrderByNombreAsc(1, texto, categoriaId);
        }
        if (!texto.isBlank()) {
            return productoRepository.findByActivoAndNombreContainingIgnoreCaseOrderByNombreAsc(1, texto);
        }
        if (categoriaId != null) {
            return productoRepository.findByActivoAndCategoria_IdCategoriaOrderByNombreAsc(1, categoriaId);
        }
        return productoRepository.findByActivoOrderByNombreAsc(1);
    }

    public List<Producto> listarActivos() {
        return productoRepository.findByActivoOrderByNombreAsc(1);
    }

    public ProductoForm obtenerFormulario(Integer id) {
        Producto producto = productoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        ProductoForm form = new ProductoForm();
        form.setIdProducto(producto.getIdProducto());
        form.setNombre(producto.getNombre());
        form.setCategoriaId(producto.getCategoria().getIdCategoria());
        form.setUnidadMedida(producto.getUnidadMedida());
        form.setPrecioVenta(producto.getPrecioVenta());
        form.setStockActual(producto.getStockActual());
        form.setStockMinimo(producto.getStockMinimo());
        return form;
    }

    @Transactional
    public Producto guardar(ProductoForm form) {
        Categoria categoria = categoriaRepository.findById(form.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
        Producto producto = form.getIdProducto() == null
                ? new Producto()
                : productoRepository.findById(form.getIdProducto()).orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        producto.setNombre(form.getNombre().trim());
        producto.setCategoria(categoria);
        producto.setUnidadMedida(form.getUnidadMedida().trim());
        producto.setPrecioVenta(form.getPrecioVenta());
        producto.setStockActual(form.getStockActual());
        producto.setStockMinimo(form.getStockMinimo());
        producto.setActivo(1);
        Producto guardado = productoRepository.save(producto);
        log.info("Producto guardado: id={}, nombre={}", guardado.getIdProducto(), guardado.getNombre());
        return guardado;
    }

    @Transactional
    public void desactivar(Integer id) {
        Producto producto = productoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        producto.setActivo(0);
        productoRepository.save(producto);
        log.info("Producto desactivado: id={}, nombre={}", producto.getIdProducto(), producto.getNombre());
    }

    public long contarCriticos() {
        return listarActivos().stream().filter(Producto::isStockCritico).count();
    }
}
