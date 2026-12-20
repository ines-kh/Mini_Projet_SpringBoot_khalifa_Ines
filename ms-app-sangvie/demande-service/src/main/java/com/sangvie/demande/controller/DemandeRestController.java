package com.sangvie.demande.controller;

import com.sangvie.demande.entities.DemandeSang;
import com.sangvie.demande.entities.StatutDemande;
import com.sangvie.demande.model.NouvelleDemande;
import com.sangvie.demande.services.IServiceDemande;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API REST des demandes de sang. */
@RestController
@RequestMapping("/api/demande")
@AllArgsConstructor
public class DemandeRestController {

    private final IServiceDemande serviceDemande;

    /** Toutes les demandes, page par page (administrateur). */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page de toutes les demandes"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> getAll(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(serviceDemande.allDemandes(page, size), HttpStatus.OK);
    }

    /** Demandes de l'hôpital connecté. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Demandes de l'hôpital connecté"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping("/moi")
    @PreAuthorize("hasRole('client_hopital')")
    public ResponseEntity<?> mesDemandes() {
        return new ResponseEntity<>(serviceDemande.mesDemandes(), HttpStatus.OK);
    }

    /** Crée une demande pour l'hôpital connecté. */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Demande créée (SATISFAITE ou EN_ATTENTE)"),
            @ApiResponse(responseCode = "404", description = "Aucun hôpital lié au compte")})
    @PostMapping("/moi")
    @PreAuthorize("hasRole('client_hopital')")
    public ResponseEntity<?> add(@Valid @RequestBody NouvelleDemande demande) {
        DemandeSang creee = serviceDemande.creer(demande);
        if (creee == null) {
            return new ResponseEntity<>("Aucun hôpital n'est lié à ce compte", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(creee, HttpStatus.CREATED);
    }

    /** Retente la réservation d'une demande en attente. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Demande relancée"),
            @ApiResponse(responseCode = "404", description = "Demande introuvable"),
            @ApiResponse(responseCode = "409", description = "La demande n'est pas en attente")})
    @PutMapping("/moi/{id}/relancer")
    @PreAuthorize("hasRole('client_hopital')")
    public ResponseEntity<?> relancer(@PathVariable int id) {
        DemandeSang demande = serviceDemande.getById(id);
        if (demande == null) {
            return new ResponseEntity<>("Demande introuvable", HttpStatus.NOT_FOUND);
        }
        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            return new ResponseEntity<>("Seule une demande en attente peut être relancée", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(serviceDemande.relancer(id), HttpStatus.OK);
    }

    /** Annule une demande et libère ses poches. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Demande annulée"),
            @ApiResponse(responseCode = "404", description = "Demande introuvable"),
            @ApiResponse(responseCode = "409", description = "Déjà annulée"),
            @ApiResponse(responseCode = "503", description = "stock-service indisponible")})
    @PutMapping("/moi/{id}/annuler")
    @PreAuthorize("hasRole('client_hopital')")
    public ResponseEntity<?> annuler(@PathVariable int id) {
        DemandeSang demande = serviceDemande.getById(id);
        if (demande == null) {
            return new ResponseEntity<>("Demande introuvable", HttpStatus.NOT_FOUND);
        }
        if (demande.getStatut() == StatutDemande.ANNULEE) {
            return new ResponseEntity<>("Demande déjà annulée", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(serviceDemande.annuler(id), HttpStatus.OK);
    }
}
