package com.sangvie.stock.dto;

/** Résultat d'une consultation ou d'une réservation. */
public record Disponibilite(boolean reservee, long disponibles) {
}
