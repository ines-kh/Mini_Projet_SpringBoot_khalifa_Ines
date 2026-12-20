package com.sangvie.hopital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Point de démarrage du microservice : gestion des hôpitaux. */
@SpringBootApplication
public class HopitalServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(HopitalServiceApplication.class, args);
    }
}
