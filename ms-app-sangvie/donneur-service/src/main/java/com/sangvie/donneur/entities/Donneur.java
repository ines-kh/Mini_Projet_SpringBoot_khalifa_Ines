package com.sangvie.donneur.entities;

import com.sangvie.donneur.entities.GroupeSanguin;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

/** Personne inscrite pour donner son sang. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Donneur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String nom;
    private String prenom;
    /** Identifie le compte Keycloak du donneur. */
    @Column(unique = true, nullable = false)
    private String email;
    private String telephone;
    private String ville;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private GroupeSanguin groupeSanguin;
    private LocalDate dateDernierDon;
    /** Centres préférés du donneur. */
    @ElementCollection
    @CollectionTable(name = "donneur_centres", joinColumns = @JoinColumn(name = "donneur_id"))
    @Column(name = "centres_id")
    private List<Integer> centreIds = new ArrayList<>();
    /** Campagnes auxquelles le donneur est inscrit (plusieurs à plusieurs). */
    @ManyToMany
    private Set<Campagne> campagnes = new HashSet<>();
}
