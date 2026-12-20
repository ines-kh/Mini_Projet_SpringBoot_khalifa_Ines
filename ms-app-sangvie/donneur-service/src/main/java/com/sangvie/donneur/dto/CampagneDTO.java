package com.sangvie.donneur.dto;

import java.time.LocalDate;

/** Campagne affichée : nombre d'inscrits, et si le donneur connecté en fait partie. */
public record CampagneDTO(Integer id, String titre, String lieu, LocalDate dateCampagne,
                          long inscrits, boolean inscrit) {
}
