package com.sangvie.notification.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Sécurité de chaque service métier : même appelé directement, sans passer par le Gateway,
 * il exige un JWT Keycloak. Le rôle est ensuite contrôlé par @PreAuthorize sur chaque action.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(TokenConverterProperties.class)
public class GlobalSecurityConfiguration {

    private final KeycloakJwtTokenConverter convertisseur;

    public GlobalSecurityConfiguration(KeycloakJwtTokenConverter convertisseur) {
        this.convertisseur = convertisseur;
    }

    /** Sans session et sans CSRF : chaque requête doit porter son jeton. Swagger reste ouvert. */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/actuator/health", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(convertisseur)))
                .build();
    }
}
