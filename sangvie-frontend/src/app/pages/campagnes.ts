import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Campagne } from '../api';
import { keycloak } from '../auth';

/** Donneur inscrit à une campagne. */
interface Participant { id: number; prenom: string; nom: string; email: string; }

/** Même page pour les deux rôles : l'admin organise, le donneur s'inscrit. */
@Component({
  imports: [FormsModule],
  template: `
    <div class="s-page">
      <header class="s-entete">
        <div class="s-titre">
          <svg viewBox="0 0 24 24" class="s-goutte" aria-hidden="true"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg>
          <div><h1>Campagnes de collecte</h1><p>{{ admin ? 'Organisez les collectes et suivez les inscriptions.' : 'Inscrivez-vous aux prochaines collectes.' }}</p></div>
        </div>
        <span class="s-slogan">Ensemble, sauvons des vies ♥</span>
      </header>
    @if (admin) {
      <section class="carte">
        <h2>Nouvelle campagne</h2>
        <form #f="ngForm" (ngSubmit)="ajouter()">
          <label>Titre <input name="titre" [(ngModel)]="nouvelle.titre" required></label>
          <label>Lieu <input name="lieu" [(ngModel)]="nouvelle.lieu" required></label>
          <label>Date <input type="date" name="date" [(ngModel)]="nouvelle.dateCampagne" required></label>
          <button class="principal" [disabled]="f.invalid">Créer</button>
        </form>
      </section>
    }
    <section class="carte">
      <h2>Campagnes</h2>
      <ul class="liste s-campagnes">
        @for (c of campagnes; track c.id) {
          <li>
            <span><strong>{{ c.titre }}</strong> — {{ c.lieu }}</span>
            <small>{{ c.dateCampagne }} · {{ c.inscrits }} inscrit(s)</small>
            @if (admin) { <button (click)="voir(c)">Inscrits</button> }
            @else if (c.inscrit) { <button (click)="desinscrire(c)">Me désinscrire</button> }
            @else { <button class="principal" (click)="inscrire(c)">M'inscrire</button> }
          </li>
        } @empty { <li class="vide">Aucune campagne.</li> }
      </ul>
    </section>
    @if (choisie) {
      <section class="carte">
        <h2>Inscrits : {{ choisie.titre }}</h2>
        <ul class="liste">
          @for (p of participants; track p.id) { <li>{{ p.prenom }} {{ p.nom }} <small>{{ p.email }}</small></li> }
          @empty { <li class="vide">Personne pour le moment.</li> }
        </ul>
      </section>
    }
    </div>
  `,
})
export class CampagnesPage implements OnInit {
  private api = inject(Api);
  private url = '/donneur-service/api/campagne';
  admin = keycloak.hasRealmRole('ADMIN');
  campagnes: Campagne[] = [];
  participants: Participant[] = [];
  choisie?: Campagne;
  nouvelle: Campagne = { titre: '', lieu: '', dateCampagne: '' };

  ngOnInit() { this.charger(); }

  /** Recharge la liste des campagnes. */
  charger() {
    this.api.get<Campagne[]>(this.url).subscribe({ next: (c) => (this.campagnes = c), error: this.api.erreur });
  }

  /** Crée une campagne puis vide le formulaire. */
  ajouter() {
    this.api.post(this.url, this.nouvelle).subscribe({
      next: () => { this.api.ok('Campagne créée'); this.nouvelle = { titre: '', lieu: '', dateCampagne: '' }; this.charger(); },
      error: this.api.erreur,
    });
  }

  /** Affiche les inscrits d'une campagne. */
  voir(c: Campagne) {
    this.api.get<Participant[]>(`${this.url}/${c.id}/participants`)
      .subscribe({ next: (p) => { this.choisie = c; this.participants = p; }, error: this.api.erreur });
  }

  /** Inscrit le donneur connecté. */
  inscrire(c: Campagne) {
    this.api.post(`${this.url}/${c.id}/inscription`)
      .subscribe({ next: () => { this.api.ok('Inscription enregistrée'); this.charger(); }, error: this.api.erreur });
  }

  /** Annule son inscription. */
  desinscrire(c: Campagne) {
    this.api.delete(`${this.url}/${c.id}/inscription`)
      .subscribe({ next: () => { this.api.ok('Inscription annulée'); this.charger(); }, error: this.api.erreur });
  }
}
