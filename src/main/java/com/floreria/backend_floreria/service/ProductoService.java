package com.floreria.backend_floreria.service;

import com.floreria.backend_floreria.exception.RecursoNoEncontradoException;
import com.floreria.backend_floreria.exception.ReglaNegocioException;
import com.floreria.backend_floreria.model.Categoria;
import com.floreria.backend_floreria.model.Producto;
import com.floreria.backend_floreria.repository.BoletaRepository;
import com.floreria.backend_floreria.repository.CategoriaRepository;
import com.floreria.backend_floreria.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final BoletaRepository boletaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           BoletaRepository boletaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.boletaRepository = boletaRepository;
    }

    public List<Producto> listar(Long categoriaId) {
        if (categoriaId != null) {
            return productoRepository.findByCategoriaId(categoriaId);
        }
        return productoRepository.findAll();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado (id " + id + ")"));
    }

    @Transactional
    public Producto crear(Producto datos) {
        Producto nuevo = new Producto();
        copiarDatos(datos, nuevo);
        return productoRepository.save(nuevo);
    }

    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto existente = obtener(id);
        copiarDatos(datos, existente);
        return productoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto existente = obtener(id);
        if (boletaRepository.existsByDetalles_Producto_Id(id)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el producto porque aparece en boletas emitidas. Deja su stock en 0.",
                    HttpStatus.CONFLICT);
        }
        productoRepository.delete(existente);
    }

    /** Copia los campos editables y resuelve la categoría real desde la BD. */
    private void copiarDatos(Producto origen, Producto destino) {
        destino.setNombre(origen.getNombre().trim());
        destino.setDescripcion(origen.getDescripcion());
        destino.setPrecio(origen.getPrecio());
        destino.setStock(origen.getStock());
        destino.setImagen(origen.getImagen());
        destino.setCategoria(resolverCategoria(origen.getCategoria()));
    }

    private Categoria resolverCategoria(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            return null;
        }
        return categoriaRepository.findById(categoria.getId())
                .orElseThrow(() -> new ReglaNegocioException(
                        "La categoría con id " + categoria.getId() + " no existe"));
    }
}
