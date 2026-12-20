import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Api } from './api';
import { keycloak } from './auth';

/** Cadre commun : menu latéral limité aux pages du rôle connecté. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="cadre">
      <aside>
        <a routerLink="/" class="logo"><img src="logo.png" alt="SangVie"></a>
        <nav>
          @if (a('ADMIN')) {
            <a routerLink="/admin/tableau" routerLinkActive="actif">Tableau de bord</a>
            <a routerLink="/admin/donneurs" routerLinkActive="actif">Donneurs et dons</a>
            <a routerLink="/admin/stock" routerLinkActive="actif">Stock de sang</a>
            <a routerLink="/admin/demandes" routerLinkActive="actif">Demandes et hôpitaux</a>
            <a routerLink="/admin/campagnes" routerLinkActive="actif">Campagnes</a>
          }
          @if (a('HOPITAL')) {
            <a routerLink="/tableau-hopital" routerLinkActive="actif">Tableau de bord</a>
            <a routerLink="/hopital" routerLinkActive="actif">Mes demandes</a>
          }
          @if (a('DONNEUR')) { <a routerLink="/donneur" routerLinkActive="actif">Mon espace donneur</a>
            <a routerLink="/campagnes" routerLinkActive="actif">Campagnes</a> }
        </nav>
        <div class="profil">
          <span class="avatar">{{ nom.charAt(0) }}</span>
          <div>{{ nom }}<small>{{ role }}</small></div>
          <button (click)="quitter()">Quitter</button>
        </div>
      </aside>
      <main><router-outlet /></main>
    </div>
    @if (api.message()) {
      <div class="toast" [class.echec]="api.echec()" (click)="api.message.set('')">{{ api.message() }}</div>
    }
  `,
})
export class App {
  api = inject(Api);
  // Nom et rôle de l'utilisateur, lus dans le jeton Keycloak
  nom: string = keycloak.tokenParsed?.['preferred_username'] ?? '';
  role = this.a('ADMIN') ? 'Administrateur' : this.a('HOPITAL') ? 'Hôpital' : 'Donneur';

  /** Vrai si l'utilisateur connecté a ce rôle. */
  a(role: string) { return keycloak.hasRealmRole(role); }
  /** Déconnexion puis retour à l'accueil. */
  quitter() { keycloak.logout({ redirectUri: location.origin }); }
}
