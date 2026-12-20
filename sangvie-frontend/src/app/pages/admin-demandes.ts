import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Demande, Hopital, Page, libelle } from '../api';

/** Supervision des demandes et gestion des hôpitaux (administrateur). */
@Component({
  imports: [FormsModule],
  template: `
    <div class="s-page">
      <header class="s-entete">
        <div class="s-titre">
          <svg viewBox="0 0 24 24" class="s-goutte" aria-hidden="true"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg>
          <div><h1>Demandes et hôpitaux</h1><p>Supervision de toutes les demandes et gestion des hôpitaux.</p></div>
        </div>
        <span class="s-slogan">Chaque demande compte ♥</span>
      </header>
    <div class="stats s-stats">
      <div class="stat"><span>Demandes</span><strong>{{ page?.totalElements ?? 0 }}</strong></div>
      <div class="stat"><span>En attente (récentes)</span><strong>{{ enAttente() }}</strong></div>
      <div class="stat"><span>Hôpitaux</span><strong>{{ hopitaux.length }}</strong></div>
    </div>
    <section class="carte">
      <h2>50 dernières demandes</h2>
      <div class="table"><table>
        <thead><tr><th>Date</th><th>Hôpital</th><th>Groupe</th><th>Poches</th><th>Priorité</th><th>Statut</th></tr></thead>
        <tbody>
          @for (d of page?.content; track d.id) {
            <tr>
              <td>{{ d.dateDemande }}</td><td><strong>{{ d.hopital.nom }}</strong></td>
              <td><span class="groupe">🩸 {{ libelle(d.groupe) }}</span></td><td>{{ d.quantite }}</td>
              <td>@if (d.urgente) { <span class="badge urgent">Urgente</span> } @else { <span class="badge">Normale</span> }</td>
              <td><span class="badge {{ d.statut }}">{{ d.statut.replace('_', ' ') }}</span></td>
            </tr>
          } @empty { <tr><td colspan="6" class="vide">Aucune demande.</td></tr> }
        </tbody>
      </table></div>
    </section>
    <div class="deux">
      <section class="carte">
        <h2>Hôpitaux partenaires</h2>
        <ul class="liste">@for (h of hopitaux; track h.id) { <li><div>{{ h.nom }}<br><small>{{ h.email }}</small></div><small>{{ h.ville }}</small></li> }</ul>
      </section>
      <section class="carte">
        <h2>Ajouter un hôpital</h2>
        <form #f="ngForm" (ngSubmit)="ajouter()">
          <label>Nom <input name="nom" [(ngModel)]="nouveau.nom" required></label>
          <label>Ville <input name="ville" [(ngModel)]="nouveau.ville" required></label>
          <label>Téléphone <input name="tel" [(ngModel)]="nouveau.telephone"></label>
          <label>Email du compte <input name="email" type="email" [(ngModel)]="nouveau.email" required email></label>
          <button class="principal" [disabled]="f.invalid">Ajouter</button>
        </form>
        <p class="sous-titre">Créez ensuite dans Keycloak un compte avec le même email et le seul rôle HOPITAL.</p>
      </section>
    </div>
    </div>
  `,
})
export class AdminDemandesPage implements OnInit {
  private api = inject(Api);
  libelle = libelle;
  page?: Page<Demande>;
  hopitaux: Hopital[] = [];
  nouveau: Hopital = { nom: '', ville: '', email: '' };

  /** Nombre de demandes en attente parmi les 50 affichées. */
  enAttente() { return this.page?.content.filter((d) => d.statut === 'EN_ATTENTE').length ?? 0; }

  /** Chargement des données à l'ouverture de la page. */
  ngOnInit() {
    this.api.get<Page<Demande>>('/demande-service/api/demande?size=50')
      .subscribe({ next: (p) => (this.page = p), error: this.api.erreur });
    this.chargerHopitaux();
  }

  /** Recharge la liste des hôpitaux. */
  chargerHopitaux() {
    this.api.get<Hopital[]>('/hopital-service/api/hopital')
      .subscribe({ next: (h) => (this.hopitaux = h), error: this.api.erreur });
  }

  /** Ajoute un hôpital puis rafraîchit la liste. */
  ajouter() {
    this.api.post('/hopital-service/api/hopital', this.nouveau)
      .subscribe({ next: () => this.chargerHopitaux(), error: this.api.erreur });
  }
}
