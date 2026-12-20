package com.sangvie.stock.dto;

import com.sangvie.stock.entities.GroupeSanguin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/** Données d'une poche à ajouter au stock. */
public record NouvellePoche(@NotNull GroupeSanguin groupe, @NotNull @PastOrPresent LocalDate dateCollecte,
                            Integer donneurId) {
}
