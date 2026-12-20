package com.sangvie.notification.clients;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Aucun utilisateur n'est connecté quand un message arrive : le service demande à Keycloak
 * un jeton pour lui-même (client_credentials), qui porte seulement le rôle SERVICE.
 */
public class JetonServiceConfig {

    /** Demande un jeton à Keycloak puis l'ajoute à la requête Feign. */
    @Bean
    RequestInterceptor jetonService(@Value("${sangvie.keycloak.token-url}") String url,
                                    @Value("${sangvie.keycloak.client-id}") String clientId,
                                    @Value("${sangvie.keycloak.client-secret}") String secret) {
        RestClient http = RestClient.create();
        return requete -> {
            var formulaire = new LinkedMultiValueMap<String, String>();
            formulaire.add("grant_type", "client_credentials");
            formulaire.add("client_id", clientId);
            formulaire.add("client_secret", secret);
            Map<?, ?> reponse = http.post().uri(url)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formulaire)
                    .retrieve()
                    .body(Map.class);
            requete.header(HttpHeaders.AUTHORIZATION, "Bearer " + reponse.get("access_token"));
        };
    }
}
