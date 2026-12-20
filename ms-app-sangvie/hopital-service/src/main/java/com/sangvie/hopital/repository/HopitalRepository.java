package com.sangvie.hopital.repository;

import com.sangvie.hopital.entities.Hopital;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Accès à la table des hôpitaux. */
public interface HopitalRepository extends JpaRepository<Hopital, Integer> {
    Optional<Hopital> findByEmail(String email);
}
