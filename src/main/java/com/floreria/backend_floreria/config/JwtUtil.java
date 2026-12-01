package com.floreria.backend_floreria.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

/**
 * Genera y valida tokens JWT firmados con HMAC-SHA256.
 * La clave y la duración se leen desde application.properties
 * (jwt.secret y jwt.expiration-ms), así no quedan "quemadas" en el código.
 */
@Component
public class JwtUtil {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration-ms}") long expirationMs) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generarToken(String email, String rol) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(email)
                .claim("rol", rol)
                .issuer("backend-floreria")
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Verifica firma y expiración. Devuelve los claims si el token es válido,
     * o vacío si fue alterado, está mal formado o ya expiró.
     */
    public Optional<Claims> validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer("backend-floreria")
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(claims);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public boolean esTokenValido(String token) {
        return validar(token).isPresent();
    }

    public String extraerEmail(String token) {
        return validar(token).map(Claims::getSubject).orElse(null);
    }

    public String extraerRol(String token) {
        return validar(token).map(c -> String.valueOf(c.get("rol"))).orElse(null);
    }

    public long extraerExpiracion(String token) {
        return validar(token).map(c -> c.getExpiration().getTime()).orElse(0L);
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}
