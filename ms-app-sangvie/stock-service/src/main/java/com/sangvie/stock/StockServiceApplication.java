package com.sangvie.stock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Point de démarrage du microservice : stock de poches. La planification est activée pour les poches périmées. */
@SpringBootApplication
@EnableScheduling
public class StockServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StockServiceApplication.class, args);
    }
}
