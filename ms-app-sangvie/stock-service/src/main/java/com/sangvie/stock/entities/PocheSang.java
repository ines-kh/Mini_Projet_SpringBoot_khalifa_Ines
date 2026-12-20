package com.sangvie.stock.entities;

import com.sangvie.stock.entities.GroupeSanguin;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

/** Poche de sang conservée dans le stock. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class PocheSang {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private GroupeSanguin groupe;
    private LocalDate dateCollecte;
    private LocalDate dateExpiration;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private StatutPoche statut;
    /** Références vers d'autres microservices : on ne garde que l'identifiant. */
    private Integer donneurId;
    private Integer demandeId;
    /** Hôpital qui a réservé : lui seul peut libérer la réservation. */
    private String reserveePar;
}
