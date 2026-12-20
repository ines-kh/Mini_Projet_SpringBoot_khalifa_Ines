package com.sangvie.centre.controller;

import com.sangvie.centre.entities.CentreCollecte;
import com.sangvie.centre.services.IServiceCentre;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API REST des centres de collecte. */
@RestController
@RequestMapping("/api/centre")
@AllArgsConstructor
public class CentreRestController {

    private final IServiceCentre serviceCentre;

    /** Liste des centres (administrateur). */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste retournée"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> getAll() {
        return new ResponseEntity<>(serviceCentre.getAll(), HttpStatus.OK);
    }

    /** Ajoute un centre (administrateur). */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Centre créé"),
            @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")})
    @PostMapping
    @PreAuthorize("hasRole('client_admin')")
    public ResponseEntity<?> add(@Valid @RequestBody CentreCollecte centre) {
        return new ResponseEntity<>(serviceCentre.ajouter(centre), HttpStatus.CREATED);
    }

    /** Aussi appelé par donneur-service pour le compte d'un donneur (nom de ses centres). */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Centre trouvé"),
            @ApiResponse(responseCode = "404", description = "Centre introuvable")})
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('client_admin', 'client_donneur')")
    public ResponseEntity<?> getById(@PathVariable int id) {
        CentreCollecte centre = serviceCentre.getById(id);
        if (centre == null) {
            return new ResponseEntity<>("Centre introuvable", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(centre, HttpStatus.OK);
    }
}
