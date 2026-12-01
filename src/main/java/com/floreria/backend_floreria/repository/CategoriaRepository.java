package com.floreria.backend_floreria.repository;

import com.floreria.backend_floreria.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}