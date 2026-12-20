package com.sangvie.demande.model;

/** Réponse de stock-service (classe non persistée). */
public record Disponibilite(boolean reservee, long disponibles) {
}
