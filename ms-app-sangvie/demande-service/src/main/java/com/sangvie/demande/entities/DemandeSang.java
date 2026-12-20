package com.sangvie.demande.entities;

import com.sangvie.demande.model.Hopital;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sangvie.demande.entities.GroupeSanguin;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** Demande de sang faite par un hôpital. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class DemandeSang {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer hopitalId;
    /** Non stocké en base : demandé à hopital-service. */
    @Transient
    private Hopital hopital;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private GroupeSanguin groupe;
    private int quantite;
    private boolean urgente;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private StatutDemande statut;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", shape = JsonFormat.Shape.STRING)
    private LocalDateTime dateDemande;
    /** Non stocké en base : demandé à stock-service au moment de l'affichage. */
    @Transient
    private Long pochesDisponibles;
}
