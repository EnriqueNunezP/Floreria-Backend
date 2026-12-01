package com.floreria.backend_floreria.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger (http://localhost:8080/swagger-ui.html).
 * Agrega el botón "Authorize" para pegar el token JWT y probar
 * los endpoints protegidos directamente desde Swagger.
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI floreriaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Margarita Florería")
                        .version("v1")
                        .description("API REST de la tienda online: autenticación JWT, productos, "
                                + "categorías, boletas (órdenes) y usuarios.\n\n"
                                + "1) Ejecuta POST /api/v1/auth/login\n"
                                + "2) Copia el token y pulsa 'Authorize'\n"
                                + "3) Prueba los endpoints protegidos.\n\n"
                                + "Usuarios de prueba: admin@floreria.cl / Admin1234*, "
                                + "vendedor@floreria.cl / Vendedor1234*, cliente@floreria.cl / Cliente1234*")
                        .contact(new Contact().name("Equipo Florería - DSY1104 Duoc UC")))
                .components(new Components().addSecuritySchemes(BEARER,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pega aquí el token obtenido en /api/v1/auth/login")));
    }
}
