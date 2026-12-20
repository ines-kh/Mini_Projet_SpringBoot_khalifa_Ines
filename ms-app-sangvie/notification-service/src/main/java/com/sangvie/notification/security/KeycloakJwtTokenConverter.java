package com.sangvie.notification.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Convertit un Jwt Keycloak en authentification Spring avec les rôles du client (TP5). */
@Component
public class KeycloakJwtTokenConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String RESOURCE_ACCESS = "resource_access";
    private static final String ROLES = "roles";

    private final JwtGrantedAuthoritiesConverter defaut = new JwtGrantedAuthoritiesConverter();
    private final TokenConverterProperties properties;

    public KeycloakJwtTokenConverter(TokenConverterProperties properties) {
        this.properties = properties;
    }

    /** Réunit les autorités standard du jeton et les rôles du client Keycloak. */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        var autorites = Stream.concat(defaut.convert(jwt).stream(), rolesDuClient(jwt))
                .collect(Collectors.toSet());
        return new JwtAuthenticationToken(jwt, autorites, jwt.getClaimAsString(properties.getPrincipalAttribute()));
    }

    /** Extrait resource_access.<resourceId>.roles et préfixe chaque rôle par ROLE_. */
    private Stream<GrantedAuthority> rolesDuClient(Jwt jwt) {
        Map<String, Object> acces = jwt.getClaimAsMap(RESOURCE_ACCESS);
        if (acces == null || !(acces.get(properties.getResourceId()) instanceof Map<?, ?> client)
                || !(client.get(ROLES) instanceof Collection<?> roles)) {
            return Stream.empty();
        }
        return roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r));
    }
}
