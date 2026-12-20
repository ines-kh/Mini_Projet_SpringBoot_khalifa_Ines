package com.sangvie.stock.services;

import com.sangvie.stock.entities.GroupeSanguin;
import com.sangvie.stock.dto.Disponibilite;
import com.sangvie.stock.dto.NouvellePoche;
import com.sangvie.stock.dto.Reservation;
import com.sangvie.stock.entities.PocheSang;
import com.sangvie.stock.entities.StatutPoche;
import com.sangvie.stock.repository.PocheRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Logique du stock : réservation, libération et péremption. */
@Service
@Transactional
public class ServiceStock implements IServiceStock {

    private final PocheRepository poches;
    private final int dureeJours;

    /** La durée de conservation vient de la configuration (42 jours par défaut). */
    public ServiceStock(PocheRepository poches, @Value("${sangvie.poche.duree-jours:42}") int dureeJours) {
        this.poches = poches;
        this.dureeJours = dureeJours;
    }

    @Transactional(readOnly = true)
    public Page<PocheSang> allPoches(int page, int size) {
        return poches.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
    }

    /** La date d'expiration est calculée à partir de la date de collecte. */
    public PocheSang ajouter(NouvellePoche n) {
        return poches.save(new PocheSang(null, n.groupe(), n.dateCollecte(), n.dateCollecte().plusDays(dureeJours),
                StatutPoche.DISPONIBLE, n.donneurId(), null, null));
    }

    @Transactional(readOnly = true)
    public PocheSang getById(int id) {
        return poches.findById(id).orElse(null);
    }

    /** La poche réservée a été transfusée. */
    public PocheSang utiliser(int id) {
        PocheSang poche = poches.findById(id).orElseThrow();
        poche.setStatut(StatutPoche.UTILISEE);
        return poche;
    }

    /** Compte les poches compatibles sans les réserver. */
    @Transactional(readOnly = true)
    public Disponibilite disponibilite(GroupeSanguin receveur) {
        return new Disponibilite(false,
                poches.countByStatutAndGroupeIn(StatutPoche.DISPONIBLE, receveur.donneursCompatibles()));
    }

    /** Tout ou rien : on réserve la quantité demandée, sinon aucune poche n'est touchée. */
    public Disponibilite reserver(Reservation r, String hopital) {
        if (!poches.findByDemandeIdAndReserveePar(r.demandeId(), hopital).isEmpty()) {
            throw new IllegalStateException("Cette demande a déjà des poches réservées");
        }
        List<PocheSang> libres = poches.findByStatutAndGroupeInOrderByDateExpiration(
                StatutPoche.DISPONIBLE, r.groupe().donneursCompatibles());
        if (libres.size() < r.quantite()) {
            return new Disponibilite(false, libres.size());
        }
        // Le groupe exact d'abord (les O- sont gardés pour les urgences), puis la date d'expiration
        libres.stream()
                .sorted((a, b) -> Boolean.compare(a.getGroupe() != r.groupe(), b.getGroupe() != r.groupe()))
                .limit(r.quantite())
                .forEach(p -> {
                    p.setStatut(StatutPoche.RESERVEE);
                    p.setDemandeId(r.demandeId());
                    p.setReserveePar(hopital);
                });
        return new Disponibilite(true, libres.size() - r.quantite());
    }

    /** Seul l'hôpital qui a réservé peut libérer. */
    public void liberer(int demandeId, String hopital) {
        poches.findByDemandeIdAndReserveePar(demandeId, hopital).stream()
                .filter(p -> p.getStatut() == StatutPoche.RESERVEE)
                .forEach(p -> {
                    p.setStatut(StatutPoche.DISPONIBLE);
                    p.setDemandeId(null);
                    p.setReserveePar(null);
                });
    }

    /** Tâche planifiée : toutes les heures, les poches périmées sortent du stock. */
    @Scheduled(initialDelay = 10_000, fixedDelay = 3_600_000)
    public void marquerExpirees() {
        poches.findByStatutInAndDateExpirationBefore(
                        List.of(StatutPoche.DISPONIBLE, StatutPoche.RESERVEE), LocalDate.now())
                .forEach(p -> p.setStatut(StatutPoche.EXPIREE));
    }
}
