import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { keycloak } from '../auth';

/** Redirige chaque utilisateur vers son espace. */
@Component({ template: `<p>Aucun espace n'est associé à ce compte.</p>` })
export class AccueilPage {
  constructor() {
    const router = inject(Router);
    const espaces: Record<string, string> = { ADMIN: '/admin/tableau', HOPITAL: '/tableau-hopital', DONNEUR: '/donneur' };
    const role = Object.keys(espaces).find((r) => keycloak.hasRealmRole(r));
    if (role) {
      router.navigateByUrl(espaces[role]);
    }
  }
}
