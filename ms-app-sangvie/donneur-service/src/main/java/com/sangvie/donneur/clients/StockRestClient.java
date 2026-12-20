package com.sangvie.donneur.clients;

import com.sangvie.donneur.configuration.RelaisJetonConfig;
import com.sangvie.donneur.model.NouvellePoche;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Communication synchrone vers stock-service. */
@FeignClient(name = "stock-service", configuration = RelaisJetonConfig.class)
public interface StockRestClient {

    /** Ajoute au stock la poche issue d'un don. */
    @PostMapping("/api/poche")
    void ajouterPoche(@RequestBody NouvellePoche poche);
}
