package com.floreria.backend_floreria.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI floreriaOpenAPI() {
        final String esquemaSeguridad = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("API Florería")
                        .description("Backend de la florería: productos, categorías, boletas y autenticación JWT")
                        .version("1.0.0"))
                .addSecurityItem(new SecurityRequirement().addList(esquemaSeguridad))
                .components(new Components()
                        .addSecuritySchemes(esquemaSeguridad, new SecurityScheme()
                                .name(esquemaSeguridad)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}