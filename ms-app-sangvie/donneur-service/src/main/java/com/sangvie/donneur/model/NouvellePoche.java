package com.sangvie.donneur.model;

import com.sangvie.donneur.entities.GroupeSanguin;

import java.time.LocalDate;

/** Poche à ajouter dans stock-service après un don (classe non persistée). */
public record NouvellePoche(GroupeSanguin groupe, LocalDate dateCollecte, Integer donneurId) {
}
