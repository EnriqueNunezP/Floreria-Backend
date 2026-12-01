package com.floreria.backend_floreria.repository;

import com.floreria.backend_floreria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaId(Long categoriaId);
    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByNombreIgnoreCase(String nombre);
}
