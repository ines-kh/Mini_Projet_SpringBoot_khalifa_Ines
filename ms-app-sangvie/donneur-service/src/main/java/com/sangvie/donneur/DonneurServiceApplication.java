package com.sangvie.donneur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/** Point de démarrage du microservice : donneurs, dons et campagnes. Feign est activé. */
@SpringBootApplication
@EnableFeignClients
public class DonneurServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DonneurServiceApplication.class, args);
    }
}
