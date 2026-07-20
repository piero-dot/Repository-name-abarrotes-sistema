package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.DetalleVenta;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.repository.ProductoRepository;
import com.abarrotes.sistema.repository.VentaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VentaService {
    private static final Logger log = LoggerFactory.getLogger(VentaService.class);
    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;

    public VentaService(ProductoRepository productoRepository, VentaRepository ventaRepository) {
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
    }

    @Transactional
    public Venta registrarVenta(List<Integer> productoIds, List<Integer> cantidades, Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("La sesión del usuario no es válida");
        }
        if (productoIds == null || cantidades == null || productoIds.isEmpty() || productoIds.size() != cantidades.size()) {
            throw new IllegalArgumentException("Agregue al menos un producto válido");
        }
        Map<Integer, Integer> items = new LinkedHashMap<>();
        for (int i = 0; i < productoIds.size(); i++) {
            Integer productoId = productoIds.get(i);
            Integer cantidad = cantidades.get(i);
            if (productoId == null || cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("Todas las cantidades deben ser mayores a cero");
            }
            items.merge(productoId, cantidad, Integer::sum);
        }
        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setUsuario(usuario);
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> item : items.entrySet()) {
            Producto producto = productoRepository.findByIdProductoAndActivo(item.getKey(), 1)
                    .orElseThrow(() -> new IllegalArgumentException("Uno de los productos no está disponible"));
            int cantidad = item.getValue();
            if (producto.getStockActual() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
            }
            BigDecimal subtotal = producto.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad));
            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecioVenta());
            detalle.setSubtotal(subtotal);
            venta.agregarDetalle(detalle);
            producto.setStockActual(producto.getStockActual() - cantidad);
            total = total.add(subtotal);
        }
        venta.setTotalVenta(total);
        Venta guardada = ventaRepository.save(venta);
        log.info("Venta registrada: id={}, total={}, usuario={}, productos={}", guardada.getIdVenta(), guardada.getTotalVenta(), usuario.getUsername(), guardada.getDetalles().size());
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Venta> listar(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return ventaRepository.buscarTodasConDetalles();
        }
        LocalDate inicio = desde == null ? LocalDate.of(2000, 1, 1) : desde;
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return ventaRepository.buscarPorFechasConDetalles(inicio.atStartOfDay(), fin.atTime(LocalTime.MAX));
    }

    public BigDecimal sumarVentas(List<Venta> ventas) {
        return ventas.stream().map(Venta::getTotalVenta).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
