package com.floreria.backend_floreria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para que el ADMIN cree o edite usuarios.
 * En la edición, si password viene vacío se mantiene la contraseña actual.
 */
public record UsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "ADMIN|VENDEDOR|CLIENTE", message = "El rol debe ser ADMIN, VENDEDOR o CLIENTE")
        String rol
) {}
