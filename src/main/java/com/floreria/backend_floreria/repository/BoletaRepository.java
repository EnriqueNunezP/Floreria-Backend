package com.floreria.backend_floreria.repository;

import com.floreria.backend_floreria.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
}