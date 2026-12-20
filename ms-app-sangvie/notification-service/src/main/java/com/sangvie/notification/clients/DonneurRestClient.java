package com.sangvie.notification.clients;

import com.sangvie.notification.entities.GroupeSanguin;
import com.sangvie.notification.model.Contact;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Client Feign vers donneur-service. */
@FeignClient(name = "donneur-service", configuration = JetonServiceConfig.class)
public interface DonneurRestClient {

    @GetMapping("/api/donneur/compatibles")
    List<Contact> compatibles(@RequestParam("groupe") GroupeSanguin groupe);
}
