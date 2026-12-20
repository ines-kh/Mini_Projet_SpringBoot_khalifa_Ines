package com.sangvie.demande.model;

import com.sangvie.demande.entities.GroupeSanguin;

/** Ordre de réservation de poches pour une demande. */
public record Reservation(GroupeSanguin groupe, int quantite, Integer demandeId) {
}
