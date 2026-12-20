package com.sangvie.demande.clients;

import com.sangvie.demande.entities.GroupeSanguin;
import com.sangvie.demande.configuration.RelaisJetonConfig;
import com.sangvie.demande.model.Disponibilite;
import com.sangvie.demande.model.Reservation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/** Communication synchrone : la réponse du stock est nécessaire pour fixer le statut de la demande. */
@FeignClient(name = "stock-service", configuration = RelaisJetonConfig.class)
public interface StockRestClient {

    /** Nombre de poches compatibles disponibles. */
    @GetMapping("/api/stock/disponibilite")
    Disponibilite disponibilite(@RequestParam("groupe") GroupeSanguin groupe);

    /** Réserve les poches d'une demande. */
    @PostMapping("/api/stock/reservation")
    Disponibilite reserver(@RequestBody Reservation reservation);

    /** Remet en stock les poches d'une demande annulée. */
    @DeleteMapping("/api/stock/reservation/{demandeId}")
    void liberer(@PathVariable("demandeId") Integer demandeId);
}
