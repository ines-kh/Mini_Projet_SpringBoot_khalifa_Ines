package com.sangvie.donneur.repository;

import com.sangvie.donneur.entities.GroupeSanguin;
import com.sangvie.donneur.entities.Donneur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Accès à la table des donneurs. */
public interface DonneurRepository extends JpaRepository<Donneur, Integer> {

    // Requêtes dérivées ; @EntityGraph charge les centres dans la même requête (pas de N+1)
    @EntityGraph(attributePaths = "centreIds")
    Optional<Donneur> findByEmail(String email);

    @EntityGraph(attributePaths = "centreIds")
    Optional<Donneur> findWithCentresById(Integer id);

    List<Donneur> findByGroupeSanguinIn(List<GroupeSanguin> groupes);

    long countByCampagnesId(Integer campagneId);

    List<Donneur> findByCampagnesIdOrderByNom(Integer campagneId);
}
