package com.sangvie.hopital.controller;

import com.sangvie.hopital.entities.Hopital;
import com.sangvie.hopital.security.Utilisateur;
import com.sangvie.hopital.services.IServiceHopital;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API REST des hôpitaux. */
@RestController
@RequestMapping("/api/hopital")
@AllArgsConstructor
public class HopitalRestController {

    private final IServiceHopital serviceHopital;

    /** Liste des hôpitaux (administrateur). */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste retournée"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> getAll() {
        return new ResponseEntity<>(serviceHopital.getAll(), HttpStatus.OK);
    }

    /** Ajoute un hôpital (administrateur). */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Hôpital créé"),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé")})
    @PostMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> add(@Valid @RequestBody Hopital hopital) {
        return new ResponseEntity<>(serviceHopital.ajouter(hopital), HttpStatus.CREATED);
    }

    /** Hôpital lié au compte connecté, retrouvé par l'email. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Hôpital lié au compte connecté"),
            @ApiResponse(responseCode = "404", description = "Aucun hôpital lié à ce compte")})
    @GetMapping("/moi")
    @PreAuthorize("hasRole('client_hopital')")
    public ResponseEntity<?> moi() {
        Hopital hopital = serviceHopital.getByEmail(Utilisateur.email());
        if (hopital == null) {
            return new ResponseEntity<>("Aucun hôpital n'est lié à ce compte", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(hopital, HttpStatus.OK);
    }

    /** Détail d'un hôpital. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Hôpital trouvé"),
            @ApiResponse(responseCode = "404", description = "Hôpital introuvable")})
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> getById(@PathVariable int id) {
        Hopital hopital = serviceHopital.getById(id);
        if (hopital == null) {
            return new ResponseEntity<>("Hôpital introuvable", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(hopital, HttpStatus.OK);
    }
}
