package com.sangvie.demande.clients;

import com.sangvie.demande.configuration.RelaisJetonConfig;
import com.sangvie.demande.model.Hopital;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Client Feign vers hopital-service : le service est trouvé par son nom dans Eureka. */
@FeignClient(name = "hopital-service", configuration = RelaisJetonConfig.class)
public interface HopitalRestClient {

    /** Hôpital du compte connecté. */
    @GetMapping("/api/hopital/moi")
    Hopital moi();

    /** Hôpital désigné par son identifiant. */
    @GetMapping("/api/hopital/{id}")
    Hopital getById(@PathVariable("id") Integer id);
}
