package com.sangvie.donneur.controller;

import com.sangvie.donneur.entities.Campagne;
import com.sangvie.donneur.security.Utilisateur;
import com.sangvie.donneur.services.IServiceCampagne;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** API REST des campagnes de collecte. */
@RestController
@RequestMapping("/api/campagne")
@AllArgsConstructor
public class CampagneRestController {

    private final IServiceCampagne serviceCampagne;

    /** Liste des campagnes, avec l'inscription du donneur connecté. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des campagnes"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping
    @PreAuthorize("hasAnyRole('client_admin', 'client_donneur')")
    public ResponseEntity<?> getAll() {
        return new ResponseEntity<>(serviceCampagne.getAll(Utilisateur.email()), HttpStatus.OK);
    }

    /** Crée une campagne (administrateur). */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Campagne créée"),
            @ApiResponse(responseCode = "400", description = "Champ manquant ou date passée")})
    @PostMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> add(@Valid @RequestBody Campagne campagne) {
        return new ResponseEntity<>(serviceCampagne.ajouter(campagne), HttpStatus.CREATED);
    }

    /** Donneurs inscrits à une campagne. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Donneurs inscrits"),
            @ApiResponse(responseCode = "404", description = "Campagne introuvable")})
    @GetMapping("/{id}/participants")
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> participants(@PathVariable int id) {
        if (serviceCampagne.getById(id) == null) {
            return new ResponseEntity<>("Campagne introuvable", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(serviceCampagne.participants(id), HttpStatus.OK);
    }

    /** Inscrit le donneur connecté. */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Inscription enregistrée"),
            @ApiResponse(responseCode = "404", description = "Campagne ou profil introuvable"),
            @ApiResponse(responseCode = "409", description = "Déjà inscrit ou campagne passée")})
    @PostMapping("/{id}/inscription")
    @PreAuthorize("hasRole('client_donneur')")
    public ResponseEntity<?> inscrire(@PathVariable int id) {
        Campagne campagne = serviceCampagne.getById(id);
        if (campagne == null || !serviceCampagne.aUnProfil(Utilisateur.email())) {
            return new ResponseEntity<>("Campagne introuvable, ou profil donneur à compléter", HttpStatus.NOT_FOUND);
        }
        if (campagne.getDateCampagne().isBefore(LocalDate.now())) {
            return new ResponseEntity<>("Cette campagne est terminée", HttpStatus.CONFLICT);
        }
        if (!serviceCampagne.inscrire(Utilisateur.email(), id)) {
            return new ResponseEntity<>("Vous êtes déjà inscrit", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    /** Désinscrit le donneur connecté. */
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Désinscription enregistrée"),
            @ApiResponse(responseCode = "404", description = "Vous n'êtes pas inscrit")})
    @DeleteMapping("/{id}/inscription")
    @PreAuthorize("hasRole('client_donneur')")
    public ResponseEntity<?> desinscrire(@PathVariable int id) {
        if (!serviceCampagne.aUnProfil(Utilisateur.email()) || !serviceCampagne.desinscrire(Utilisateur.email(), id)) {
            return new ResponseEntity<>("Vous n'êtes pas inscrit à cette campagne", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
