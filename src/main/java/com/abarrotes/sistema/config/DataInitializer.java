package com.abarrotes.sistema.config;

import com.abarrotes.sistema.model.Categoria;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Usuario;
import com.abarrotes.sistema.repository.CategoriaRepository;
import com.abarrotes.sistema.repository.ProductoRepository;
import com.abarrotes.sistema.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner cargarDatos(CategoriaRepository categoriaRepository,
                                   ProductoRepository productoRepository,
                                   UsuarioRepository usuarioRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            Map<String, Categoria> categorias = new LinkedHashMap<>();
            categorias.put("Abarrotes", obtenerCategoria(categoriaRepository, "Abarrotes", "Productos básicos de despensa"));
            categorias.put("Bebidas", obtenerCategoria(categoriaRepository, "Bebidas", "Bebidas sin alcohol"));
            categorias.put("Lácteos", obtenerCategoria(categoriaRepository, "Lácteos", "Leche y derivados"));
            categorias.put("Limpieza", obtenerCategoria(categoriaRepository, "Limpieza", "Productos de higiene y limpieza"));
            categorias.put("Snacks", obtenerCategoria(categoriaRepository, "Snacks", "Galletas, chocolates y bocaditos"));

            List<DatoProducto> productos = List.of(
                    new DatoProducto("Arroz Extra 1 kg", "Abarrotes", "Bolsa", "4.80", 35, 8),
                    new DatoProducto("Azúcar Rubia 1 kg", "Abarrotes", "Bolsa", "4.20", 28, 7),
                    new DatoProducto("Fideos Spaghetti 500 g", "Abarrotes", "Paquete", "3.20", 30, 8),
                    new DatoProducto("Aceite Vegetal 1 L", "Abarrotes", "Botella", "10.50", 18, 5),
                    new DatoProducto("Sal Yodada 1 kg", "Abarrotes", "Bolsa", "2.30", 20, 5),
                    new DatoProducto("Atún en Lata 170 g", "Abarrotes", "Lata", "6.80", 16, 4),
                    new DatoProducto("Avena 500 g", "Abarrotes", "Bolsa", "4.50", 14, 4),
                    new DatoProducto("Lenteja 500 g", "Abarrotes", "Bolsa", "4.30", 12, 4),
                    new DatoProducto("Agua Mineral 625 ml", "Bebidas", "Botella", "2.00", 40, 10),
                    new DatoProducto("Gaseosa Cola 1.5 L", "Bebidas", "Botella", "7.50", 22, 6),
                    new DatoProducto("Jugo de Naranja 1 L", "Bebidas", "Caja", "6.20", 4, 5),
                    new DatoProducto("Bebida Energética 250 ml", "Bebidas", "Lata", "5.50", 10, 3),
                    new DatoProducto("Leche Evaporada 400 g", "Lácteos", "Lata", "4.60", 26, 7),
                    new DatoProducto("Yogurt Fresa 1 L", "Lácteos", "Botella", "7.80", 8, 3),
                    new DatoProducto("Queso Fresco 250 g", "Lácteos", "Paquete", "9.50", 6, 3),
                    new DatoProducto("Mantequilla 200 g", "Lácteos", "Paquete", "8.40", 3, 3),
                    new DatoProducto("Detergente 800 g", "Limpieza", "Bolsa", "12.50", 15, 4),
                    new DatoProducto("Lejía 1 L", "Limpieza", "Botella", "4.00", 18, 5),
                    new DatoProducto("Jabón de Tocador", "Limpieza", "Unidad", "3.20", 24, 6),
                    new DatoProducto("Papel Higiénico 4 rollos", "Limpieza", "Paquete", "8.90", 9, 4),
                    new DatoProducto("Galletas de Soda", "Snacks", "Paquete", "2.50", 30, 8),
                    new DatoProducto("Galletas de Chocolate", "Snacks", "Paquete", "3.00", 20, 5),
                    new DatoProducto("Chocolate en Barra", "Snacks", "Unidad", "3.50", 12, 4),
                    new DatoProducto("Papas Fritas 150 g", "Snacks", "Bolsa", "5.80", 2, 3),
                    new DatoProducto("Caramelos Surtidos 100 g", "Snacks", "Bolsa", "2.80", 0, 3)
            );

            for (DatoProducto dato : productos) {
                if (productoRepository.findByNombreIgnoreCase(dato.nombre()).isEmpty()) {
                    Producto producto = new Producto();
                    producto.setNombre(dato.nombre());
                    producto.setCategoria(categorias.get(dato.categoria()));
                    producto.setUnidadMedida(dato.unidad());
                    producto.setPrecioVenta(new BigDecimal(dato.precio()));
                    producto.setStockActual(dato.stock());
                    producto.setStockMinimo(dato.minimo());
                    producto.setActivo(1);
                    productoRepository.save(producto);
                }
            }

            if (usuarioRepository.findByUsernameIgnoreCase("admin").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNombre("Administrador");
                admin.setApellido("Principal");
                admin.setUsername("admin");
                admin.setPasswordHash(passwordEncoder.encode("Admin123*"));
                admin.setRol("ADMIN");
                admin.setActivo(1);
                usuarioRepository.save(admin);
            }

            if (usuarioRepository.findByUsernameIgnoreCase("empleado").isEmpty()) {
                Usuario empleado = new Usuario();
                empleado.setNombre("Empleado");
                empleado.setApellido("Ventas");
                empleado.setUsername("empleado");
                empleado.setPasswordHash(passwordEncoder.encode("Empleado123*"));
                empleado.setRol("EMPLEADO");
                empleado.setActivo(1);
                usuarioRepository.save(empleado);
            }
        };
    }

    private Categoria obtenerCategoria(CategoriaRepository repository, String nombre, String descripcion) {
        return repository.findByNombreIgnoreCase(nombre).orElseGet(() -> {
            Categoria categoria = new Categoria();
            categoria.setNombre(nombre);
            categoria.setDescripcion(descripcion);
            return repository.save(categoria);
        });
    }

    private record DatoProducto(String nombre, String categoria, String unidad, String precio, int stock, int minimo) {
    }
}
