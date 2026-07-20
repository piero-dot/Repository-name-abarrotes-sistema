package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.Categoria;
import com.abarrotes.sistema.model.DetalleVenta;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.model.Venta;
import com.abarrotes.sistema.repository.CategoriaRepository;
import com.abarrotes.sistema.repository.ProductoRepository;
import com.abarrotes.sistema.repository.UsuarioRepository;
import com.abarrotes.sistema.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BackupService {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final VentaRepository ventaRepository;

    public BackupService(CategoriaRepository categoriaRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository,
                         VentaRepository ventaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.ventaRepository = ventaRepository;
    }

    @Transactional(readOnly = true)
    public String generarSql() {
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE DATABASE IF NOT EXISTS abarrotes_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;\n");
        sql.append("USE abarrotes_db;\n");
        sql.append("SET FOREIGN_KEY_CHECKS=0;\n");
        sql.append("DELETE FROM detalle_venta;\n");
        sql.append("DELETE FROM ventas;\n");
        sql.append("DELETE FROM productos;\n");
        sql.append("DELETE FROM categorias;\n");
        sql.append("DELETE FROM usuarios;\n");

        for (Categoria categoria : categoriaRepository.findAll()) {
            sql.append("INSERT INTO categorias (id_categoria,nombre,descripcion) VALUES (")
                    .append(categoria.getIdCategoria()).append(",'")
                    .append(escapar(categoria.getNombre())).append("','")
                    .append(escapar(categoria.getDescripcion())).append("');\n");
        }

        for (Producto producto : productoRepository.findAll()) {
            sql.append("INSERT INTO productos (id_producto,nombre,id_categoria,unidad_medida,precio_venta,stock_actual,stock_minimo,activo) VALUES (")
                    .append(producto.getIdProducto()).append(",'")
                    .append(escapar(producto.getNombre())).append("',")
                    .append(producto.getCategoria().getIdCategoria()).append(",'")
                    .append(escapar(producto.getUnidadMedida())).append("',")
                    .append(producto.getPrecioVenta()).append(',')
                    .append(producto.getStockActual()).append(',')
                    .append(producto.getStockMinimo()).append(',')
                    .append(producto.getActivo()).append(");\n");
        }

        for (Usuario usuario : usuarioRepository.findAll()) {
            sql.append("INSERT INTO usuarios (id_usuario,nombre,apellido,username,password_hash,rol,activo) VALUES (")
                    .append(usuario.getIdUsuario()).append(",'")
                    .append(escapar(usuario.getNombre())).append("','")
                    .append(escapar(usuario.getApellido())).append("','")
                    .append(escapar(usuario.getUsername())).append("','")
                    .append(escapar(usuario.getPasswordHash())).append("','")
                    .append(escapar(usuario.getRol())).append("',")
                    .append(usuario.getActivo()).append(");\n");
        }

        List<Venta> ventas = ventaRepository.buscarTodasConDetalles();
        for (Venta venta : ventas) {
            sql.append("INSERT INTO ventas (id_venta,fecha,total_venta,id_usuario) VALUES (")
                    .append(venta.getIdVenta()).append(",'")
                    .append(FECHA.format(venta.getFecha())).append("',")
                    .append(venta.getTotalVenta()).append(',')
                    .append(venta.getUsuario().getIdUsuario()).append(");\n");
        }

        for (Venta venta : ventas) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                sql.append("INSERT INTO detalle_venta (id_detalle,id_venta,id_producto,cantidad,precio_unitario,subtotal) VALUES (")
                        .append(detalle.getIdDetalle()).append(',')
                        .append(venta.getIdVenta()).append(',')
                        .append(detalle.getProducto().getIdProducto()).append(',')
                        .append(detalle.getCantidad()).append(',')
                        .append(detalle.getPrecioUnitario()).append(',')
                        .append(detalle.getSubtotal()).append(");\n");
            }
        }

        sql.append("SET FOREIGN_KEY_CHECKS=1;\n");
        return sql.toString();
    }

    private String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("\\", "\\\\").replace("'", "''");
    }
}
