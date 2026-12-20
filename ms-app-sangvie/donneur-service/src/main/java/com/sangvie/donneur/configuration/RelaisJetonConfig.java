package com.sangvie.donneur.configuration;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Configuration OpenFeign : transmet le JWT de l'utilisateur connecté au service appelé.
 * Pas de @Configuration : chaque client Feign la choisit explicitement.
 */
public class RelaisJetonConfig {

    /** Ajoute l'en-tête Authorization à chaque appel Feign sortant. */
    @Bean
    RequestInterceptor relaisJeton() {
        return requete -> {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwt) {
                requete.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.getToken().getTokenValue());
            }
        };
    }
}
