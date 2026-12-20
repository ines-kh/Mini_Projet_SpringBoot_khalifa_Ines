package com.sangvie.donneur.controller;

import com.sangvie.donneur.entities.GroupeSanguin;
import com.sangvie.donneur.security.Utilisateur;
import com.sangvie.donneur.dto.DonneurDTO;
import com.sangvie.donneur.services.IServiceDonneur;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API REST des donneurs. Les actions sont séparées par rôle. */
@RestController
@RequestMapping("/api/donneur")
@AllArgsConstructor
public class DonneurRestController {

    private final IServiceDonneur serviceDonneur;

    // ----- Fonctions de l'administrateur -----

    /** Liste paginée des donneurs. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page de donneurs"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> getAll(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(serviceDonneur.allDonneurs(page, size), HttpStatus.OK);
    }

    /** Détail d'un donneur. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Donneur trouvé"),
            @ApiResponse(responseCode = "404", description = "Donneur introuvable")})
    @GetMapping("/{id:\\d+}")
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> getById(@PathVariable int id) {
        DonneurDTO dto = serviceDonneur.getById(id);
        if (dto == null) {
            return new ResponseEntity<>("Donneur introuvable", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    /** Ajoute un donneur. */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Donneur créé"),
            @ApiResponse(responseCode = "409", description = "Email absent ou déjà utilisé")})
    @PostMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> add(@Valid @RequestBody DonneurDTO dto) {
        DonneurDTO cree = dto.getEmail() == null ? null : serviceDonneur.ajouter(dto);
        if (cree == null) {
            return new ResponseEntity<>("Email absent ou déjà utilisé", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(cree, HttpStatus.CREATED);
    }

    /** Modifie un donneur. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Donneur modifié"),
            @ApiResponse(responseCode = "404", description = "Donneur introuvable")})
    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @RequestBody DonneurDTO dto) {
        DonneurDTO modifie = serviceDonneur.modifier(id, dto);
        if (modifie == null) {
            return new ResponseEntity<>("Donneur introuvable", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(modifie, HttpStatus.OK);
    }

    /** Associe un centre préféré à un donneur. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Centre associé"),
            @ApiResponse(responseCode = "404", description = "Donneur ou centre introuvable"),
            @ApiResponse(responseCode = "409", description = "Centre déjà associé")})
    @PostMapping("/{id:\\d+}/centre/{centreId}")
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> addCentre(@PathVariable int id, @PathVariable int centreId) {
        DonneurDTO donneur = serviceDonneur.getById(id);
        var centre = serviceDonneur.getCentre(centreId);
        if (donneur == null || centre == null) {
            return new ResponseEntity<>("Donneur ou centre introuvable", HttpStatus.NOT_FOUND);
        }
        if (donneur.getCentres().contains(centre.nom())) {
            return new ResponseEntity<>("Ce centre est déjà associé au donneur", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(serviceDonneur.ajouterCentre(id, centreId), HttpStatus.OK);
    }

    // ----- Fonctions du donneur (toujours sur ses propres données) -----

    /** Profil du donneur connecté. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Profil trouvé"),
            @ApiResponse(responseCode = "404", description = "Profil pas encore créé")})
    @GetMapping("/moi")
    @PreAuthorize("hasRole('client_donneur')")
    public ResponseEntity<?> moi() {
        DonneurDTO dto = serviceDonneur.monProfil(Utilisateur.email());
        if (dto == null) {
            return new ResponseEntity<>("Complétez d'abord votre profil", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    /** Crée ou met à jour son propre profil. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Profil enregistré"),
            @ApiResponse(responseCode = "400", description = "Champ manquant ou invalide")})
    @PutMapping("/moi")
    @PreAuthorize("hasRole('client_donneur')")
    public ResponseEntity<?> saveMoi(@Valid @RequestBody DonneurDTO dto) {
        return new ResponseEntity<>(serviceDonneur.enregistrerMonProfil(Utilisateur.email(), dto), HttpStatus.OK);
    }

    /** Historique de ses dons. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Historique des dons"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping("/moi/dons")
    @PreAuthorize("hasRole('client_donneur')")
    public ResponseEntity<?> mesDons() {
        return new ResponseEntity<>(serviceDonneur.mesDons(Utilisateur.email()), HttpStatus.OK);
    }

    // ----- Fonction technique réservée au service de notification -----

    /** Donneurs à prévenir pour un groupe donné. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Donneurs compatibles et éligibles"),
            @ApiResponse(responseCode = "403", description = "Réservé au service de notification")})
    @GetMapping("/compatibles")
    @PreAuthorize("hasRole('client_service')")
    public ResponseEntity<?> compatibles(@RequestParam GroupeSanguin groupe) {
        return new ResponseEntity<>(serviceDonneur.donneursCompatibles(groupe), HttpStatus.OK);
    }
}
