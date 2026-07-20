package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.repository.ProductoRepository;
import com.abarrotes.sistema.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {
    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private VentaRepository ventaRepository;

    private VentaService ventaService;
    private Usuario usuario;

    @BeforeEach
    void preparar() {
        ventaService = new VentaService(productoRepository, ventaRepository);
        usuario = new Usuario();
        usuario.setIdUsuario(2);
        usuario.setUsername("empleado");
    }

    @Test
    void registraVentaConVariosProductos() {
        Producto arroz = producto(1, "Arroz", "4.50", 10);
        Producto aceite = producto(2, "Aceite", "10.00", 8);
        when(productoRepository.findByIdProductoAndActivo(1, 1)).thenReturn(Optional.of(arroz));
        when(productoRepository.findByIdProductoAndActivo(2, 1)).thenReturn(Optional.of(aceite));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Venta venta = ventaService.registrarVenta(List.of(1, 2), List.of(2, 1), usuario);

        assertEquals(new BigDecimal("19.00"), venta.getTotalVenta());
        assertEquals(2, venta.getDetalles().size());
        assertEquals(8, arroz.getStockActual());
        assertEquals(7, aceite.getStockActual());
        assertEquals(usuario, venta.getUsuario());
    }

    @Test
    void agrupaProductosDuplicados() {
        Producto arroz = producto(1, "Arroz", "4.00", 10);
        when(productoRepository.findByIdProductoAndActivo(1, 1)).thenReturn(Optional.of(arroz));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Venta venta = ventaService.registrarVenta(List.of(1, 1), List.of(2, 3), usuario);

        assertEquals(1, venta.getDetalles().size());
        assertEquals(5, venta.getDetalles().getFirst().getCantidad());
        assertEquals(5, arroz.getStockActual());
    }

    @Test
    void rechazaStockInsuficiente() {
        Producto producto = producto(1, "Leche", "4.00", 2);
        when(productoRepository.findByIdProductoAndActivo(1, 1)).thenReturn(Optional.of(producto));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(List.of(1), List.of(3), usuario));

        assertEquals("Stock insuficiente para Leche", error.getMessage());
        assertEquals(2, producto.getStockActual());
    }

    @Test
    void rechazaCantidadNoValida() {
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(List.of(1), List.of(0), usuario));
    }

    @Test
    void rechazaSesionInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(List.of(1), List.of(1), null));
    }

    private Producto producto(Integer id, String nombre, String precio, int stock) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setNombre(nombre);
        producto.setPrecioVenta(new BigDecimal(precio));
        producto.setStockActual(stock);
        producto.setStockMinimo(2);
        producto.setActivo(1);
        return producto;
    }
}
