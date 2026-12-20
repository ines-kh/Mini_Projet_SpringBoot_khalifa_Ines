package com.sangvie.notification.model;

/** Coordonnées d'un donneur reçues de donneur-service. */
public record Contact(Integer id, String prenom, String nom, String email) {
}
