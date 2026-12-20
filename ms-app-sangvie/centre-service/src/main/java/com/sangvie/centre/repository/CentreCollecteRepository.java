package com.sangvie.centre.repository;

import com.sangvie.centre.entities.CentreCollecte;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table des centres ; les méthodes CRUD viennent de JpaRepository. */
public interface CentreCollecteRepository extends JpaRepository<CentreCollecte, Integer> {
}
