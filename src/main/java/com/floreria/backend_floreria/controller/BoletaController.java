package com.floreria.backend_floreria.controller;

import com.floreria.backend_floreria.model.Boleta;
import com.floreria.backend_floreria.model.DetalleBoleta;
import com.floreria.backend_floreria.repository.BoletaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@CrossOrigin(origins = "http://localhost:3000")
public class BoletaController {

    private final BoletaRepository boletaRepository;

    public BoletaController(BoletaRepository boletaRepository) {
        this.boletaRepository = boletaRepository;
    }

    @GetMapping
    public List<Boleta> listar() {
        return boletaRepository.findAll();
    }

    @GetMapping("/{id}")
    public Boleta obtenerPorId(@PathVariable Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Boleta crear(@RequestBody Boleta boleta) {
        int totalCalculado = 0;
        if (boleta.getDetalles() != null) {
            for (DetalleBoleta det : boleta.getDetalles()) {
                det.setBoleta(boleta);
                int precio = det.getPrecioUnitario() != null ? det.getPrecioUnitario() : 0;
                int cant = det.getCantidad() != null ? det.getCantidad() : 1;
                int sub = precio * cant;
                det.setSubtotal(sub);
                totalCalculado += sub;
            }
        }
        boleta.setTotal(boleta.getTotal() != null && boleta.getTotal() > 0 ? boleta.getTotal() : totalCalculado);
        return boletaRepository.save(boleta);
    }
}