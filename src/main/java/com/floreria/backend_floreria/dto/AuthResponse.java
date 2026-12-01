package com.floreria.backend_floreria.dto;

/**
 * Respuesta de login/registro/refresh.
 * expiraEn: fecha de expiración del token en milisegundos (epoch).
 */
public record AuthResponse(
        String token,
        long expiraEn,
        Long id,
        String nombre,
        String email,
        String rol
) {}
