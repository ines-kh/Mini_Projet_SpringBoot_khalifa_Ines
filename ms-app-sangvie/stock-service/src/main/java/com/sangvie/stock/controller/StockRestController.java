package com.sangvie.stock.controller;

import com.sangvie.stock.entities.GroupeSanguin;
import com.sangvie.stock.security.Utilisateur;
import com.sangvie.stock.dto.Reservation;
import com.sangvie.stock.services.IServiceStock;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API REST utilisée par l'hôpital, directement ou par demande-service. */
@RestController
@RequestMapping("/api/stock")
@PreAuthorize("hasRole('client_hopital')")
@AllArgsConstructor
public class StockRestController {

    private final IServiceStock serviceStock;

    /** Poches compatibles avec un receveur. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Nombre de poches compatibles"),
            @ApiResponse(responseCode = "403", description = "Réservé au rôle HOPITAL")})
    @GetMapping("/disponibilite")
    public ResponseEntity<?> disponibilite(@RequestParam GroupeSanguin groupe) {
        return new ResponseEntity<>(serviceStock.disponibilite(groupe), HttpStatus.OK);
    }

    /** Réserve des poches pour une demande. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservée, ou stock insuffisant"),
            @ApiResponse(responseCode = "409", description = "Demande déjà réservée")})
    @PostMapping("/reservation")
    public ResponseEntity<?> reserver(@Valid @RequestBody Reservation reservation) {
        return new ResponseEntity<>(serviceStock.reserver(reservation, Utilisateur.email()), HttpStatus.OK);
    }

    /** Annule la réservation d'une demande. */
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Réservation libérée"),
            @ApiResponse(responseCode = "403", description = "Réservé au rôle HOPITAL")})
    @DeleteMapping("/reservation/{demandeId}")
    public ResponseEntity<?> liberer(@PathVariable int demandeId) {
        serviceStock.liberer(demandeId, Utilisateur.email());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
