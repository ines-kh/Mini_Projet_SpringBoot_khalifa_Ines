package com.sangvie.donneur.dto;

/** Seules informations transmises au service de notification. */
public record ContactDTO(Integer id, String prenom, String nom, String email) {
}
