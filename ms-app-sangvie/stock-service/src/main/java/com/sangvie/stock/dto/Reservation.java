package com.sangvie.stock.dto;

import com.sangvie.stock.entities.GroupeSanguin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Ordre de réservation de poches pour une demande. */
public record Reservation(@NotNull GroupeSanguin groupe, @Min(1) int quantite, @NotNull Integer demandeId) {
}
