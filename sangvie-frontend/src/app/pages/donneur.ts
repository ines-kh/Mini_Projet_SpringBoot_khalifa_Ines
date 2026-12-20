import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api, Don, Donneur, GROUPES, Notification, libelle } from '../api';

/** Espace personnel du donneur : profil, alertes et dons. */
@Component({
  imports: [FormsModule, RouterLink],
  template: `
    <div class="t-page">
      <header class="t-heros">
        <div>
          <h1>Bonjour {{ profil.prenom }} 👋</h1>
          <p>Votre sang peut sauver une vie. Merci d’être là.</p>
          <div class="t-boutons"><a class="t-bouton plein" routerLink="/campagnes">Voir les collectes</a></div>
        </div>
        <div class="t-goutte"><strong>{{ profil.id ? libelle(profil.groupeSanguin) : '—' }}</strong><small>Mon groupe</small></div>
      </header>

      <div class="t-stats">
        <div class="t-stat"><span>🩸</span><strong>{{ dons.length }}</strong><small>Dons effectués</small></div>
        <div class="t-stat"><span>🔔</span><strong>{{ notifications.length }}</strong><small>Alertes reçues</small></div>
        <div class="t-stat"><span>📅</span><strong>{{ profil.dateDernierDon || '—' }}</strong><small>Dernier don</small></div>
      </div>

    <section class="carte">
      <h2>Mon profil</h2>
      <form #f="ngForm" (ngSubmit)="enregistrer()">
        <label>Prénom <input name="prenom" [(ngModel)]="profil.prenom" required></label>
        <label>Nom <input name="nom" [(ngModel)]="profil.nom" required></label>
        <label>Téléphone <input name="tel" [(ngModel)]="profil.telephone"></label>
        <label>Ville <input name="ville" [(ngModel)]="profil.ville" required></label>
        <label>Groupe sanguin <select name="groupe" [(ngModel)]="profil.groupeSanguin" required>@for (g of groupes; track g) { <option [value]="g">{{ libelle(g) }}</option> }</select></label>
        <button class="principal" [disabled]="f.invalid">Enregistrer</button>
      </form>
    </section>
    <div class="deux">
      <section class="carte">
        <h2>Mes alertes</h2>
        @for (n of notifications; track n.id) {
          <article class="alerte"><strong>{{ n.sujet }}</strong> <small>{{ n.dateEnvoi }}</small><p>{{ n.message }}</p></article>
        } @empty { <p class="vide">Aucune alerte.</p> }
      </section>
      <section class="carte">
        <h2>Mes dons</h2>
        <ul class="t-fil">
          @for (d of dons; track d.id) { <li><strong>{{ d.centre }}</strong><small>{{ d.dateDon }}</small></li> }
          @empty { <li class="vide">Aucun don enregistré.</li> }
        </ul>
      </section>
    </div>
    </div>
  `,
})
export class DonneurPage implements OnInit {
  private api = inject(Api);
  groupes = GROUPES;
  libelle = libelle;
  profil: Donneur = { nom: '', prenom: '', ville: '', groupeSanguin: 'O_POS' };
  notifications: Notification[] = [];
  dons: Don[] = [];

  /** Charge le profil, les alertes et les dons. */
  ngOnInit() {
    this.api.get<Donneur>('/donneur-service/api/donneur/moi')
      .subscribe({ next: (p) => (this.profil = p), error: this.api.erreur });
    this.api.get<Notification[]>('/notification-service/api/notification/moi')
      .subscribe({ next: (n) => (this.notifications = n), error: this.api.erreur });
    this.api.get<Don[]>('/donneur-service/api/donneur/moi/dons')
      .subscribe({ next: (d) => (this.dons = d), error: this.api.erreur });
  }

  /** Enregistre les modifications du profil. */
  enregistrer() {
    this.api.put<Donneur>('/donneur-service/api/donneur/moi', this.profil)
      .subscribe({ next: (p) => { this.profil = p; this.api.ok('Profil enregistré'); }, error: this.api.erreur });
  }
}
