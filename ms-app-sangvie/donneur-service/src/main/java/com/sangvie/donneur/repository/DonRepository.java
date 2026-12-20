package com.sangvie.donneur.repository;

import com.sangvie.donneur.entities.Don;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès à la table des dons ; la requête suit la relation vers le donneur. */
public interface DonRepository extends JpaRepository<Don, Integer> {

    List<Don> findByDonneurEmailOrderByDateDonDesc(String email);
}
