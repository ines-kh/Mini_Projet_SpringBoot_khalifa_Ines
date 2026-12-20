package com.sangvie.notification.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Accès à l'utilisateur connecté : son email (lu dans le JWT) identifie ses propres données. */
public final class Utilisateur {

    private Utilisateur() {
    }

    /** Email du compte connecté, en minuscules. */
    public static String email() {
        var auth = (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getToken().getClaimAsString("email");
        if (email == null) {
            throw new IllegalStateException("Le compte n'a pas d'adresse email");
        }
        return email.toLowerCase();
    }
}
