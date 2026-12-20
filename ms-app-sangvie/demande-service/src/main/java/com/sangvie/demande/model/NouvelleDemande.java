package com.sangvie.demande.model;

import com.sangvie.demande.entities.GroupeSanguin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Ce que l'hôpital a le droit d'envoyer : ni statut, ni hôpital, ni date. */
public record NouvelleDemande(@NotNull GroupeSanguin groupe, @Min(1) @Max(20) int quantite, boolean urgente) {
}
