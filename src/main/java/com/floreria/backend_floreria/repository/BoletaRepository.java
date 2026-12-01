package com.floreria.backend_floreria.repository;

import com.floreria.backend_floreria.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByOrderByFechaEmisionDesc();
    List<Boleta> findByUsuarioEmailOrderByFechaEmisionDesc(String email);
    boolean existsByDetalles_Producto_Id(Long productoId);
    boolean existsByUsuarioId(Long usuarioId);
}
