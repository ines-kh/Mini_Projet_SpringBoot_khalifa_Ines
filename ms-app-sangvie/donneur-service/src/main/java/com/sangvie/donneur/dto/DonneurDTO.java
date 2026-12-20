package com.sangvie.donneur.dto;

import com.sangvie.donneur.entities.GroupeSanguin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/** Données d'un donneur exposées par l'API : les centres sont réduits à leurs noms. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DonneurDTO {
    private Integer id;
    @NotBlank
    private String nom;
    @NotBlank
    private String prenom;
    @Email
    private String email;
    private String telephone;
    @NotBlank
    private String ville;
    @NotNull
    private GroupeSanguin groupeSanguin;
    private LocalDate dateDernierDon;
    private List<String> centres;
}
