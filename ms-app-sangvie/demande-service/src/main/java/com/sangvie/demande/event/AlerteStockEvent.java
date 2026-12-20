package com.sangvie.demande.event;

import com.sangvie.demande.entities.GroupeSanguin;
import lombok.*;

/** Message envoyé quand le stock ne suffit pas. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AlerteStockEvent {
    private Integer demandeId;
    private GroupeSanguin groupe;
    private int quantite;
    private boolean urgente;
    private String hopital;
    private String ville;
}
