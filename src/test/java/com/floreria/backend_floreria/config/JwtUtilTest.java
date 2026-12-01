package com.floreria.backend_floreria.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas de generación y verificación de tokens JWT. */
class JwtUtilTest {

    private static final String SECRET = "ClaveDePruebaParaTestsDeJwt_32caracteres!";

    @Test
    void tokenGenerado_esValido_yContieneEmailYRol() {
        JwtUtil jwt = new JwtUtil(SECRET, 60_000);
        String token = jwt.generarToken("admin@floreria.cl", "ADMIN");

        assertThat(jwt.esTokenValido(token)).isTrue();
        assertThat(jwt.extraerEmail(token)).isEqualTo("admin@floreria.cl");
        assertThat(jwt.extraerRol(token)).isEqualTo("ADMIN");
        assertThat(jwt.extraerExpiracion(token)).isGreaterThan(System.currentTimeMillis());
    }

    @Test
    void tokenAlterado_noEsValido() {
        JwtUtil jwt = new JwtUtil(SECRET, 60_000);
        String token = jwt.generarToken("cliente@floreria.cl", "CLIENTE");
        String alterado = token.substring(0, token.length() - 2) + "xx";

        assertThat(jwt.esTokenValido(alterado)).isFalse();
    }

    @Test
    void tokenFirmadoConOtraClave_noEsValido() {
        JwtUtil jwtA = new JwtUtil(SECRET, 60_000);
        JwtUtil jwtB = new JwtUtil("OtraClaveDistintaParaFirmarTokens_32+", 60_000);
        String token = jwtB.generarToken("cliente@floreria.cl", "ADMIN");

        assertThat(jwtA.esTokenValido(token)).isFalse();
    }

    @Test
    void tokenExpirado_noEsValido() {
        JwtUtil jwt = new JwtUtil(SECRET, -1_000); // nace expirado
        String token = jwt.generarToken("cliente@floreria.cl", "CLIENTE");

        assertThat(jwt.esTokenValido(token)).isFalse();
    }

    @Test
    void claveCorta_lanzaError() {
        assertThatThrownBy(() -> new JwtUtil("corta", 60_000))
                .isInstanceOf(IllegalStateException.class);
    }
}
