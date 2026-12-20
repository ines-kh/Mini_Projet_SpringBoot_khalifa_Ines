package com.sangvie.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.cloud.gateway.discovery.DiscoveryClientRouteDefinitionLocator;
import org.springframework.cloud.gateway.discovery.DiscoveryLocatorProperties;
import org.springframework.context.annotation.Bean;

/** Point de démarrage du microservice : porte d'entrée unique des clients (port 8888). */
@SpringBootApplication
public class GatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
    }

    /** Routage dynamique : une route est créée pour chaque service enregistré dans Eureka. */
    @Bean
    DiscoveryClientRouteDefinitionLocator locator(ReactiveDiscoveryClient client, DiscoveryLocatorProperties props) {
        return new DiscoveryClientRouteDefinitionLocator(client, props);
    }
}
