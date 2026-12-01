package com.floreria.backend_floreria.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Compra enviada desde el carrito. Solo se envía el id del producto y la
 * cantidad: el precio y el total los calcula el backend con los datos de la
 * base de datos (el cliente no puede manipular precios).
 */
public record BoletaRequest(
        @NotEmpty(message = "La compra debe tener al menos un producto")
        List<@Valid Item> items
) {
    public record Item(
            @NotNull(message = "productoId es obligatorio")
            Long productoId,

            @NotNull(message = "cantidad es obligatoria")
            @Min(value = 1, message = "La cantidad mínima es 1")
            Integer cantidad
    ) {}
}
