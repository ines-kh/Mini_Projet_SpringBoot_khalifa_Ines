package com.sangvie.notification.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Ajoute le bouton "Authorize" de Swagger pour coller le JWT. */
@Configuration
public class SwaggerConfiguration {

    /** Déclare l'authentification par jeton (Bearer JWT) dans la documentation. */
    @Bean
    OpenAPI openAPI() {
        String nom = "Bearer Authentication";
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList(nom))
                .components(new Components().addSecuritySchemes(nom,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
