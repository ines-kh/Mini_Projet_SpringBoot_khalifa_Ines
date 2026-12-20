package com.sangvie.notification.controller;

import com.sangvie.notification.security.Utilisateur;
import com.sangvie.notification.entities.Notification;
import com.sangvie.notification.services.IServiceNotification;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API REST des alertes. */
@RestController
@RequestMapping("/api/notification")
@AllArgsConstructor
public class NotificationRestController {

    private final IServiceNotification service;

    /** Alertes du donneur connecté. */
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des alertes"),
            @ApiResponse(responseCode = "401", description = "Jeton absent"),
            @ApiResponse(responseCode = "403", description = "Réservé au rôle DONNEUR")})
    @GetMapping("/moi")
    @PreAuthorize("hasRole('client_donneur')")
    public List<Notification> mesNotifications() {
        return service.mesNotifications(Utilisateur.email());
    }
}
