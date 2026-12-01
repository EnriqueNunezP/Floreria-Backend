package com.floreria.backend_floreria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Cambio de estado de una boleta (solo ADMIN). */
public record EstadoRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "COMPLETADA|ENVIADA|ANULADA", message = "Estado inválido: use COMPLETADA, ENVIADA o ANULADA")
        String estado
) {}
