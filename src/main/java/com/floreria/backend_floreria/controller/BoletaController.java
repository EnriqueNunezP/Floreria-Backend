package com.floreria.backend_floreria.controller;

import com.floreria.backend_floreria.config.OpenApiConfig;
import com.floreria.backend_floreria.dto.BoletaRequest;
import com.floreria.backend_floreria.dto.EstadoRequest;
import com.floreria.backend_floreria.model.Boleta;
import com.floreria.backend_floreria.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@Tag(name = "Boletas (órdenes)", description = "Compras de la tienda. CLIENTE/ADMIN compran; ADMIN/VENDEDOR ven todas; solo ADMIN modifica")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas (ADMIN, VENDEDOR)")
    @ApiResponse(responseCode = "200", description = "Lista de boletas, de la más reciente a la más antigua")
    @ApiResponse(responseCode = "403", description = "Rol sin permiso")
    public List<Boleta> listar() {
        return boletaService.listarTodas();
    }

    @GetMapping("/mis-boletas")
    @Operation(summary = "Mis compras (cualquier usuario autenticado)")
    @ApiResponse(responseCode = "200", description = "Boletas del usuario dueño del token")
    public List<Boleta> misBoletas(Authentication authentication) {
        return boletaService.listarPorUsuario(authentication.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de boleta (ADMIN, VENDEDOR)")
    @ApiResponse(responseCode = "200", description = "Boleta con sus detalles")
    @ApiResponse(responseCode = "404", description = "No existe")
    public Boleta obtenerPorId(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear boleta / comprar (CLIENTE, ADMIN)",
            description = "Ejemplo: {\"items\":[{\"productoId\":1,\"cantidad\":2}]}. "
                    + "El backend toma precios de la BD, valida y descuenta stock, y asocia la boleta al usuario del token.")
    @ApiResponse(responseCode = "201", description = "Boleta creada")
    @ApiResponse(responseCode = "400", description = "Carrito vacío, producto inexistente o stock insuficiente")
    @ApiResponse(responseCode = "401", description = "Sin token")
    public Boleta crear(@Valid @RequestBody BoletaRequest request, Authentication authentication) {
        return boletaService.crear(request, authentication.getName());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado (ADMIN)", description = "COMPLETADA, ENVIADA o ANULADA. Al anular se devuelve el stock.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "Estado inválido o boleta ya anulada")
    @ApiResponse(responseCode = "404", description = "No existe")
    public Boleta cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        return boletaService.cambiarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar boleta (ADMIN)", description = "Si no estaba anulada, devuelve el stock.")
    @ApiResponse(responseCode = "204", description = "Eliminada")
    @ApiResponse(responseCode = "404", description = "No existe")
    public void eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
    }
}
