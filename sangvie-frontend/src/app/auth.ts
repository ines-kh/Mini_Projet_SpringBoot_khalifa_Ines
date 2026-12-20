import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';
import { from, switchMap } from 'rxjs';

/** Adresse du Gateway, seul point d'entrée du backend. */
export const API = 'http://localhost:8888';

// Instance unique Keycloak : le port doit correspondre à celui du serveur local
export const keycloak = new Keycloak({
  url: 'http://localhost:8087',
  realm: 'springboot-ms-sangvie',
  clientId: 'sangvie-auth',
});

/** Ajoute le JWT aux appels vers le Gateway (et le renouvelle s'il expire bientôt). */
export const jetonInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(API)) {
    return next(req);
  }
  return from(keycloak.updateToken(30)).pipe(
    switchMap(() => next(req.clone({ setHeaders: { Authorization: `Bearer ${keycloak.token}` } }))),
  );
};

/** Une page n'est ouverte que pour le rôle indiqué dans sa route. */
export const roleGuard: CanActivateFn = (route) =>
  keycloak.hasRealmRole(route.data['role']) || inject(Router).createUrlTree(['/']);
