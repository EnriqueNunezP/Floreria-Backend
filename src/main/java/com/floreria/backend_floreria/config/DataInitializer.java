package com.floreria.backend_floreria.config;

import com.floreria.backend_floreria.model.Categoria;
import com.floreria.backend_floreria.model.Producto;
import com.floreria.backend_floreria.model.Usuario;
import com.floreria.backend_floreria.repository.CategoriaRepository;
import com.floreria.backend_floreria.repository.ProductoRepository;
import com.floreria.backend_floreria.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Datos iniciales para poder probar el sistema apenas se levanta:
 *  - Un usuario por cada rol (ADMIN, VENDEDOR, CLIENTE).
 *  - Categorías Flores, Ofertas y Regalos con sus productos.
 * Cada registro se crea solo si no existe: así los cambios hechos desde
 * el panel admin (stock, precios) no se pisan al reiniciar el backend.
 * Las imágenes (/productos/*.jpg) están en la carpeta public del frontend.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner cargarDatosIniciales(UsuarioRepository usuarioRepository,
                                                  CategoriaRepository categoriaRepository,
                                                  ProductoRepository productoRepository,
                                                  PasswordEncoder passwordEncoder) {
        return args -> {
            // ---------- Usuarios de demostración ----------
            crearUsuarioSiNoExiste(usuarioRepository, passwordEncoder,
                    "Administradora Florería", "admin@floreria.cl", "Admin1234*", "ADMIN");
            crearUsuarioSiNoExiste(usuarioRepository, passwordEncoder,
                    "Vendedor Florería", "vendedor@floreria.cl", "Vendedor1234*", "VENDEDOR");
            crearUsuarioSiNoExiste(usuarioRepository, passwordEncoder,
                    "Cliente Florería", "cliente@floreria.cl", "Cliente1234*", "CLIENTE");

            // ---------- Categorías ----------
            Categoria flores = obtenerOCrearCategoria(categoriaRepository,
                    "Flores", "Solo flores frescas y ramos clásicos");
            Categoria ofertas = obtenerOCrearCategoria(categoriaRepository,
                    "Ofertas", "Flores con agregado de bombones y promos especiales");
            Categoria regalos = obtenerOCrearCategoria(categoriaRepository,
                    "Regalos", "Rosas eternas, peluches florales y detalles para regalar");

            // ---------- Flores ----------
            crearProductoSiNoExiste(productoRepository, "Ramo de 12 Rosas Rojas",
                    "Solo flores frescas seleccionadas con follaje verde y envoltura cuidada.",
                    22990, 20, "/productos/rosas-rojas.jpg", flores);
            crearProductoSiNoExiste(productoRepository, "Bouquet de Tulipanes Frescos",
                    "Solo flores de temporada en tonos vibrantes para regalar.",
                    19990, 15, "/productos/tulipanes.jpg", flores);
            crearProductoSiNoExiste(productoRepository, "Ramo de 6 Girasoles",
                    "Girasoles frescos con papel kraft y lazo, llenos de alegría y color.",
                    17990, 14, "/productos/girasoles.jpg", flores);
            crearProductoSiNoExiste(productoRepository, "Ramo de Lilium Blancos",
                    "Elegantes lilium blancos de aroma suave, ideales para ocasiones especiales.",
                    21990, 10, "/productos/lilium.jpg", flores);
            crearProductoSiNoExiste(productoRepository, "Gerbera Rosada en Florero",
                    "Una gerbera rosada fresca presentada en un pequeño florero de vidrio.",
                    12990, 25, "/productos/gerbera.jpg", flores);
            crearProductoSiNoExiste(productoRepository, "Ramo Primaveral Mixto",
                    "Mezcla de flores de estación en tonos pasteles con follaje decorativo.",
                    24990, 12, "/productos/primaveral.jpg", flores);

            // ---------- Ofertas (flores + bombones) ----------
            crearProductoSiNoExiste(productoRepository, "Ramo 6 Rosas + Caja de Bombones",
                    "Rosas frescas acompañadas de caja de bombones de chocolate.",
                    27990, 12, "/productos/rosas-bombones.jpg", ofertas);
            crearProductoSiNoExiste(productoRepository, "Caja Corazón con Rosas y Bombones",
                    "Arreglo floral en caja especial con bombones dorados incluidos.",
                    32390, 10, "/productos/caja-corazon.jpg", ofertas);
            crearProductoSiNoExiste(productoRepository, "Gerbera con Caja de Bombones",
                    "Una gerbera fresca con lazo y una caja de bombones para sorprender.",
                    17290, 18, "/productos/gerbera-bombones.jpg", ofertas);
            crearProductoSiNoExiste(productoRepository, "Cartera con 6 Rosas y Bombones",
                    "Cartera decorativa con seis rosas rojas, gypsophila y bombones.",
                    31090, 8, "/productos/cartera-rosas.jpg", ofertas);

            // ---------- Regalos ----------
            crearProductoSiNoExiste(productoRepository, "Caja de 20 Rosas de Jabón",
                    "Rosas de jabón aromáticas en caja, un detalle que dura para siempre.",
                    33490, 9, "/productos/rosas-jabon.jpg", regalos);
            crearProductoSiNoExiste(productoRepository, "Osito de Rosas Rosadas",
                    "Osito hecho con rosas artificiales rosadas, presentado en caja negra.",
                    29990, 7, "/productos/osito-rosas.jpg", regalos);
        };
    }

    private void crearUsuarioSiNoExiste(UsuarioRepository repo, PasswordEncoder encoder,
                                        String nombre, String email, String password, String rol) {
        if (repo.findByEmail(email).isEmpty()) {
            Usuario u = new Usuario();
            u.setNombre(nombre);
            u.setEmail(email);
            u.setPassword(encoder.encode(password));
            u.setRol(rol);
            repo.save(u);
        }
    }

    private Categoria obtenerOCrearCategoria(CategoriaRepository repo, String nombre, String descripcion) {
        return repo.findByNombreIgnoreCase(nombre).orElseGet(() -> {
            Categoria c = new Categoria();
            c.setNombre(nombre);
            c.setDescripcion(descripcion);
            return repo.save(c);
        });
    }

    private void crearProductoSiNoExiste(ProductoRepository repo, String nombre, String descripcion,
                                         int precio, int stock, String imagen, Categoria categoria) {
        if (repo.existsByNombreIgnoreCase(nombre)) {
            return;
        }
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setImagen(imagen);
        p.setCategoria(categoria);
        repo.save(p);
    }
}
