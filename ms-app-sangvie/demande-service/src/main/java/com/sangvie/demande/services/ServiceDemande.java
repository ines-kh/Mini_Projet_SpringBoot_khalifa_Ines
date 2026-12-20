package com.sangvie.demande.services;

import com.sangvie.demande.clients.HopitalRestClient;
import com.sangvie.demande.clients.StockRestClient;
import com.sangvie.demande.model.Hopital;
import com.sangvie.demande.config.RabbitConfig;
import com.sangvie.demande.entities.DemandeSang;
import com.sangvie.demande.entities.StatutDemande;
import com.sangvie.demande.event.AlerteStockEvent;
import com.sangvie.demande.model.NouvelleDemande;
import com.sangvie.demande.model.Reservation;
import com.sangvie.demande.repository.DemandeRepository;
import feign.FeignException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Logique des demandes : appels au stock et aux hôpitaux, alerte RabbitMQ. */
@Slf4j
@Service
@AllArgsConstructor
public class ServiceDemande implements IServiceDemande {

    private final DemandeRepository demandes;
    private final HopitalRestClient hopitaux;
    private final StockRestClient stock;
    private final RabbitTemplate rabbitTemplate;

    /** Toutes les demandes, les plus récentes d'abord. */
    public Page<DemandeSang> allDemandes(int page, int size) {
        var resultat = demandes.findAll(PageRequest.of(page, size, Sort.by("dateDemande").descending()));
        // Un seul appel à hopital-service par hôpital présent dans la page
        Map<Integer, Hopital> cache = new HashMap<>();
        resultat.forEach(d -> d.setHopital(cache.computeIfAbsent(d.getHopitalId(), this::hopital)));
        return resultat;
    }

    /** Pour les demandes en attente, on complète l'affichage avec le stock actuel (appel synchrone). */
    public List<DemandeSang> mesDemandes() {
        Hopital hopital = monHopital();
        if (hopital == null) {
            return List.of();
        }
        var liste = demandes.findByHopitalIdOrderByUrgenteDescDateDemandeDesc(hopital.id());
        liste.forEach(d -> d.setHopital(hopital));
        liste.stream()
                .filter(d -> d.getStatut() == StatutDemande.EN_ATTENTE)
                .forEach(d -> d.setPochesDisponibles(stockDisponible(d)));
        return liste;
    }

    /** Un hôpital ne peut voir que ses propres demandes. */
    public DemandeSang getById(int id) {
        Hopital hopital = monHopital();
        if (hopital == null) {
            return null;
        }
        DemandeSang demande = demandes.findByIdAndHopitalId(id, hopital.id()).orElse(null);
        if (demande != null) {
            demande.setHopital(hopital);
        }
        return demande;
    }

    /** Retourne null si aucun hôpital n'est lié au compte. */
    public DemandeSang creer(NouvelleDemande n) {
        Hopital hopital = monHopital();
        if (hopital == null) {
            return null;
        }
        DemandeSang demande = demandes.save(new DemandeSang(null, hopital.id(), hopital, n.groupe(), n.quantite(),
                n.urgente(), StatutDemande.EN_ATTENTE, LocalDateTime.now(), null));
        reserver(demande);
        if (demande.getStatut() == StatutDemande.EN_ATTENTE) {
            // Stock insuffisant ou injoignable : les donneurs sont alertés (communication asynchrone)
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_ALERTE,
                    new AlerteStockEvent(demande.getId(), demande.getGroupe(), demande.getQuantite(),
                            demande.isUrgente(), hopital.nom(), hopital.ville()));
        }
        return demande;
    }

    /** Hôpital du compte connecté, ou null s'il n'y en a pas. */
    private Hopital monHopital() {
        try {
            return hopitaux.moi();
        } catch (FeignException.NotFound e) {
            return null;
        }
    }

    /** Pour l'administrateur : la liste reste lisible même si hopital-service est arrêté. */
    private Hopital hopital(Integer id) {
        try {
            return hopitaux.getById(id);
        } catch (FeignException e) {
            return new Hopital(id, "Hôpital n° " + id, null, null, null);
        }
    }

    /** Nouvelle tentative, par exemple après des dons. */
    public DemandeSang relancer(int id) {
        DemandeSang demande = getById(id);
        reserver(demande);
        return demande;
    }

    /** Libère les poches puis passe la demande à ANNULEE. */
    public DemandeSang annuler(int id) {
        DemandeSang demande = getById(id);
        // Si stock-service est arrêté, l'annulation échoue (503) pour ne pas laisser des poches bloquées
        stock.liberer(demande.getId());
        demande.setStatut(StatutDemande.ANNULEE);
        return demandes.save(demande);
    }

    /** Si stock-service est en panne, la demande est conservée EN_ATTENTE au lieu d'échouer. */
    private void reserver(DemandeSang demande) {
        try {
            var reponse = stock.reserver(
                    new Reservation(demande.getGroupe(), demande.getQuantite(), demande.getId()));
            if (reponse.reservee()) {
                demande.setStatut(StatutDemande.SATISFAITE);
                demandes.save(demande);
            }
        } catch (FeignException e) {
            log.warn("stock-service injoignable, demande {} mise en attente : {}", demande.getId(), e.getMessage());
        }
    }

    /** Stock actuel, ou null si stock-service ne répond pas. */
    private Long stockDisponible(DemandeSang demande) {
        try {
            return stock.disponibilite(demande.getGroupe()).disponibles();
        } catch (FeignException e) {
            return null;
        }
    }
}
