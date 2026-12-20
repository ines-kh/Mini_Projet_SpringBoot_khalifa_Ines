package com.sangvie.donneur.clients;

import com.sangvie.donneur.configuration.RelaisJetonConfig;
import com.sangvie.donneur.model.Centre;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Client Feign vers centre-service (appel synchrone). */
@FeignClient(name = "centre-service", configuration = RelaisJetonConfig.class)
public interface CentreRestClient {

    @GetMapping("/api/centre/{id}")
    Centre getById(@PathVariable("id") Integer id);
}
