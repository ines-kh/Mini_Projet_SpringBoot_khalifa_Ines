package com.sangvie.donneur.repository;

import com.sangvie.donneur.entities.Campagne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux campagnes, triées par date. */
public interface CampagneRepository extends JpaRepository<Campagne, Integer> {
    List<Campagne> findAllByOrderByDateCampagneAsc();
}
