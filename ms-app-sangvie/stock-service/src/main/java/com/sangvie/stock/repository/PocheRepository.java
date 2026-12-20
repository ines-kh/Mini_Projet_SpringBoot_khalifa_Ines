package com.sangvie.stock.repository;

import com.sangvie.stock.entities.GroupeSanguin;
import com.sangvie.stock.entities.PocheSang;
import com.sangvie.stock.entities.StatutPoche;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.List;

/** Accès à la table des poches. */
public interface PocheRepository extends JpaRepository<PocheSang, Integer> {

    /** Verrouille les poches lues : deux hôpitaux ne peuvent pas réserver la même. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<PocheSang> findByStatutAndGroupeInOrderByDateExpiration(StatutPoche statut, List<GroupeSanguin> groupes);

    long countByStatutAndGroupeIn(StatutPoche statut, List<GroupeSanguin> groupes);

    List<PocheSang> findByDemandeIdAndReserveePar(Integer demandeId, String reserveePar);

    List<PocheSang> findByStatutInAndDateExpirationBefore(List<StatutPoche> statuts, LocalDate date);
}
