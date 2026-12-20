package com.sangvie.notification.event;

import com.sangvie.notification.entities.GroupeSanguin;
import lombok.*;

/** Même structure que le message publié par demande-service. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AlerteStockEvent {
    private Integer demandeId;
    private GroupeSanguin groupe;
    private int quantite;
    private boolean urgente;
    private String hopital;
    private String ville;
}
