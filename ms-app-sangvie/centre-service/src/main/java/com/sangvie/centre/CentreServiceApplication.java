package com.sangvie.centre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Point de démarrage du microservice : gestion des centres de collecte. */
@SpringBootApplication
public class CentreServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CentreServiceApplication.class, args);
    }
}
