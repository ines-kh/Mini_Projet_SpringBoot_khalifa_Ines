package com.sangvie.donneur.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** Don de sang effectué par un donneur dans un centre. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Don {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDate dateDon;
    /** Plusieurs dons pour un même donneur. */
    @ManyToOne
    private Donneur donneur;
    /** Identifiant du centre, géré par centre-service. */
    private Integer centreId;
}
