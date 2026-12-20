package com.sangvie.demande;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/** Point de démarrage du microservice : demandes de sang. Feign est activé pour appeler les autres services. */
@SpringBootApplication
@EnableFeignClients
public class DemandeServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemandeServiceApplication.class, args);
    }
}
