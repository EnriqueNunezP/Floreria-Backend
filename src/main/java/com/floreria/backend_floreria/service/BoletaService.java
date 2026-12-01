package com.floreria.backend_floreria.service;

import com.floreria.backend_floreria.dto.BoletaRequest;
import com.floreria.backend_floreria.exception.RecursoNoEncontradoException;
import com.floreria.backend_floreria.exception.ReglaNegocioException;
import com.floreria.backend_floreria.model.Boleta;
import com.floreria.backend_floreria.model.DetalleBoleta;
import com.floreria.backend_floreria.model.Producto;
import com.floreria.backend_floreria.model.Usuario;
import com.floreria.backend_floreria.repository.BoletaRepository;
import com.floreria.backend_floreria.repository.ProductoRepository;
import com.floreria.backend_floreria.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de negocio de las compras:
 *  1. Valida que cada producto exista y tenga stock suficiente.
 *  2. Toma el precio desde la base de datos (no desde el frontend).
 *  3. Calcula subtotales y total.
 *  4. Descuenta el stock.
 *  5. Asocia la boleta al usuario autenticado (sacado del token JWT).
 * Todo ocurre en una transacción: si algo falla, no se guarda nada.
 */
@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(BoletaRepository boletaRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Boleta> listarTodas() {
        return boletaRepository.findAllByOrderByFechaEmisionDesc();
    }

    public List<Boleta> listarPorUsuario(String email) {
        return boletaRepository.findByUsuarioEmailOrderByFechaEmisionDesc(email);
    }

    public Boleta obtener(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada (id " + id + ")"));
    }

    @Transactional
    public Boleta crear(BoletaRequest request, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + emailUsuario));

        // Agrupa ítems repetidos del mismo producto (ej: 2 líneas del producto 1 => 1 línea con la suma)
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (BoletaRequest.Item item : request.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        int total = 0;

        for (Map.Entry<Long, Integer> entry : cantidades.entrySet()) {
            Producto producto = productoRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ReglaNegocioException(
                            "El producto con id " + entry.getKey() + " no existe"));
            int cantidad = entry.getValue();

            if (producto.getStock() < cantidad) {
                throw new ReglaNegocioException("Stock insuficiente para '" + producto.getNombre()
                        + "': disponible " + producto.getStock() + ", solicitado " + cantidad);
            }

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio() * cantidad);
            boleta.agregarDetalle(detalle);
            total += detalle.getSubtotal();

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);
        }

        boleta.setTotal(total);
        return boletaRepository.save(boleta);
    }

    /**
     * Cambia el estado de la boleta. Si se ANULA, el stock vuelve a los productos.
     */
    @Transactional
    public Boleta cambiarEstado(Long id, String nuevoEstado) {
        Boleta boleta = obtener(id);
        if (Boleta.ESTADO_ANULADA.equals(boleta.getEstado())) {
            throw new ReglaNegocioException("La boleta ya está anulada y no se puede modificar");
        }
        if (Boleta.ESTADO_ANULADA.equals(nuevoEstado)) {
            devolverStock(boleta);
        }
        boleta.setEstado(nuevoEstado);
        return boletaRepository.save(boleta);
    }

    @Transactional
    public void eliminar(Long id) {
        Boleta boleta = obtener(id);
        if (!Boleta.ESTADO_ANULADA.equals(boleta.getEstado())) {
            devolverStock(boleta);
        }
        boletaRepository.delete(boleta);
    }

    private void devolverStock(Boleta boleta) {
        for (DetalleBoleta detalle : boleta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }
    }
}
