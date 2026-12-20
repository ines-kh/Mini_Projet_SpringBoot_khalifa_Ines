package com.sangvie.stock.controller;

import com.sangvie.stock.dto.NouvellePoche;
import com.sangvie.stock.entities.PocheSang;
import com.sangvie.stock.entities.StatutPoche;
import com.sangvie.stock.services.IServiceStock;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API REST des poches de sang (administrateur). */
@RestController
@RequestMapping("/api/poche")
@PreAuthorize("hasRole('client_admin')")
@AllArgsConstructor
public class PocheRestController {

    private final IServiceStock serviceStock;

    /** Toutes les poches, page par page. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page de poches"),
            @ApiResponse(responseCode = "403", description = "Rôle non autorisé")})
    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(serviceStock.allPoches(page, size), HttpStatus.OK);
    }

    /** Ajoute une poche au stock. */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Poche ajoutée"),
            @ApiResponse(responseCode = "400", description = "Donnée invalide")})
    @PostMapping
    public ResponseEntity<?> add(@Valid @RequestBody NouvellePoche poche) {
        return new ResponseEntity<>(serviceStock.ajouter(poche), HttpStatus.CREATED);
    }

    /** Marque une poche réservée comme utilisée. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Poche utilisée"),
            @ApiResponse(responseCode = "404", description = "Poche introuvable"),
            @ApiResponse(responseCode = "409", description = "La poche n'est pas réservée")})
    @PutMapping("/{id}/utiliser")
    public ResponseEntity<?> utiliser(@PathVariable int id) {
        PocheSang poche = serviceStock.getById(id);
        if (poche == null) {
            return new ResponseEntity<>("Poche introuvable", HttpStatus.NOT_FOUND);
        }
        if (poche.getStatut() != StatutPoche.RESERVEE) {
            return new ResponseEntity<>("Seule une poche réservée peut être marquée utilisée", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(serviceStock.utiliser(id), HttpStatus.OK);
    }
}
