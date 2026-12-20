package com.sangvie.donneur.controller;

import com.sangvie.donneur.dto.DonDTO;
import com.sangvie.donneur.services.IServiceDonneur;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Enregistrement des dons par l'administrateur. */
@RestController
@RequestMapping("/api/don")
@PreAuthorize("hasRole('client_admin')")
@AllArgsConstructor
public class DonRestController {

    private final IServiceDonneur serviceDonneur;

    /** Enregistre un don : la poche est ajoutée au stock. */
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Don enregistré et poche ajoutée au stock"),
            @ApiResponse(responseCode = "404", description = "Donneur ou centre introuvable"),
            @ApiResponse(responseCode = "409", description = "Don trop récent"),
            @ApiResponse(responseCode = "503", description = "stock-service indisponible")})
    @PostMapping
    public ResponseEntity<?> add(@RequestParam int donneurId, @RequestParam int centreId) {
        if (serviceDonneur.getById(donneurId) == null || serviceDonneur.getCentre(centreId) == null) {
            return new ResponseEntity<>("Donneur ou centre introuvable", HttpStatus.NOT_FOUND);
        }
        DonDTO don = serviceDonneur.enregistrerDon(donneurId, centreId);
        if (don == null) {
            return new ResponseEntity<>("Dernier don trop récent", HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(don, HttpStatus.CREATED);
    }
}
