package com.sangvie.gateway.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Premier contrôle d'accès : chaque URL appartient à un seul rôle.
 * Toute URL non listée est refusée.
 */
@Configuration
@EnableWebFluxSecurity
@EnableConfigurationProperties(TokenConverterProperties.class)
public class GlobalSecurityConfiguration {

    private final KeycloakJwtTokenConverter convertisseur;

    public GlobalSecurityConfiguration(KeycloakJwtTokenConverter convertisseur) {
        this.convertisseur = convertisseur;
    }

    // Préfixes des services, tels qu'ils apparaissent dans l'URL du Gateway
    private static final String D = "/donneur-service/api";
    private static final String S = "/stock-service/api";
    private static final String H = "/demande-service/api";
    private static final String N = "/notification-service/api";
    private static final String P = "/hopital-service/api";
    private static final String C = "/centre-service/api";

    /** Règles d'accès : la première règle qui correspond à l'URL s'applique. */
    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsSource()))
                .authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        // Donneur
                        .pathMatchers(D + "/donneur/moi", D + "/donneur/moi/**").hasRole("client_donneur")
                        .pathMatchers(D + "/donneur/compatibles").hasRole("client_service")
                        .pathMatchers(D + "/donneur/**", D + "/don/**").hasRole("client_admin")
                        // Campagnes
                        .pathMatchers(D + "/campagne/*/inscription").hasRole("client_donneur")
                        .pathMatchers(HttpMethod.GET, D + "/campagne").hasAnyRole("client_admin", "client_donneur")
                        .pathMatchers(D + "/campagne", D + "/campagne/**").hasRole("client_admin")
                        // Centres
                        .pathMatchers(C + "/centre", C + "/centre/**").hasRole("client_admin")
                        // Stock
                        .pathMatchers(S + "/stock/**").hasRole("client_hopital")
                        .pathMatchers(S + "/poche/**").hasRole("client_admin")
                        // Demandes
                        .pathMatchers(H + "/demande/moi/**", H + "/demande/moi").hasRole("client_hopital")
                        .pathMatchers(H + "/demande").hasRole("client_admin")
                        // Hôpitaux
                        .pathMatchers(P + "/hopital/moi").hasRole("client_hopital")
                        .pathMatchers(P + "/hopital", P + "/hopital/**").hasRole("client_admin")
                        // Notifications
                        .pathMatchers(N + "/notification/moi").hasRole("client_donneur")
                        .anyExchange().denyAll())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(convertisseur)))
                .build();
    }

    /** Autorise le front Angular (port 4200) à appeler le Gateway. */
    private CorsConfigurationSource corsSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
