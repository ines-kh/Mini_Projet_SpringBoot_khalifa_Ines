package com.sangvie.demande.repository;

import com.sangvie.demande.entities.DemandeSang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Accès à la table des demandes, avec des requêtes dérivées du nom des méthodes. */
public interface DemandeRepository extends JpaRepository<DemandeSang, Integer> {

    /** Les demandes urgentes apparaissent en premier. */
    List<DemandeSang> findByHopitalIdOrderByUrgenteDescDateDemandeDesc(Integer hopitalId);

    /** Une demande, seulement si elle appartient à cet hôpital. */
    Optional<DemandeSang> findByIdAndHopitalId(Integer id, Integer hopitalId);
}
