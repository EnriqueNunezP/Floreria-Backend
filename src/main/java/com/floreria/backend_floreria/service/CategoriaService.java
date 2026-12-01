package com.floreria.backend_floreria.service;

import com.floreria.backend_floreria.exception.RecursoNoEncontradoException;
import com.floreria.backend_floreria.exception.ReglaNegocioException;
import com.floreria.backend_floreria.model.Categoria;
import com.floreria.backend_floreria.repository.CategoriaRepository;
import com.floreria.backend_floreria.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria obtener(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada (id " + id + ")"));
    }

    @Transactional
    public Categoria crear(Categoria datos) {
        String nombre = datos.getNombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe una categoría llamada '" + nombre + "'", HttpStatus.CONFLICT);
        }
        Categoria nueva = new Categoria();
        nueva.setNombre(nombre);
        nueva.setDescripcion(datos.getDescripcion());
        return categoriaRepository.save(nueva);
    }

    @Transactional
    public Categoria actualizar(Long id, Categoria datos) {
        Categoria existente = obtener(id);
        String nombre = datos.getNombre().trim();
        categoriaRepository.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new ReglaNegocioException("Ya existe una categoría llamada '" + nombre + "'", HttpStatus.CONFLICT);
                });
        existente.setNombre(nombre);
        existente.setDescripcion(datos.getDescripcion());
        return categoriaRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria existente = obtener(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar la categoría porque tiene productos asociados", HttpStatus.CONFLICT);
        }
        categoriaRepository.delete(existente);
    }
}
