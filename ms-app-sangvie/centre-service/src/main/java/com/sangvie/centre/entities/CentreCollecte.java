package com.sangvie.centre.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/** Lieu où un donneur peut donner son sang. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class CentreCollecte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank
    private String nom;
    @NotBlank
    private String ville;
}
