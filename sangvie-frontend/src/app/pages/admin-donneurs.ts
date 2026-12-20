import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Centre, Donneur, GROUPES, Page, libelle } from '../api';

/** Gestion des donneurs, des dons et des centres (administrateur). */
@Component({
  imports: [FormsModule],
  template: `
    <div class="s-page fond-donneurs">
      <header class="s-entete">
        <div class="s-titre">
          <svg viewBox="0 0 24 24" class="s-goutte" aria-hidden="true"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg>
          <div><h1>Donneurs et dons</h1><p>Gérez les donneurs, les centres de collecte et enregistrez les dons.</p></div>
        </div>
        <span class="s-slogan">Un don, des vies ♥</span>
      </header>
    <div class="stats s-stats">
      <div class="stat"><span>Donneurs inscrits</span><strong>{{ page?.totalElements ?? 0 }}</strong></div>
      <div class="stat"><span>Centres de collecte</span><strong>{{ centres.length }}</strong></div>
    </div>
    <section class="carte">
      <h2>Liste des donneurs</h2>
      <div class="table"><table>
        <thead><tr><th>Donneur</th><th>Email</th><th>Groupe</th><th>Ville</th><th>Dernier don</th><th>Centres favoris</th></tr></thead>
        <tbody>
          @for (d of page?.content; track d.id) {
            <tr>
              <td><strong>{{ d.prenom }} {{ d.nom }}</strong></td><td>{{ d.email }}</td>
              <td><span class="groupe">{{ libelle(d.groupeSanguin) }}</span></td>
              <td>{{ d.ville }}</td><td>{{ d.dateDernierDon || '—' }}</td><td>{{ d.centres?.join(', ') || '—' }}</td>
            </tr>
          } @empty { <tr><td colspan="6" class="vide">Aucun donneur.</td></tr> }
        </tbody>
      </table></div>
      <div class="pagination">
        <button class="petit" (click)="charger(numero - 1)" [disabled]="numero === 0">Précédent</button>
        Page {{ numero + 1 }} / {{ page?.totalPages || 1 }}
        <button class="petit" (click)="charger(numero + 1)" [disabled]="numero + 1 >= (page?.totalPages ?? 1)">Suivant</button>
      </div>
    </section>
    <section class="carte">
      <h2>Enregistrer un don</h2>
      <form (ngSubmit)="don()">
        <label>Donneur <select name="donneur" [(ngModel)]="donneurId">
          @for (d of page?.content; track d.id) { <option [ngValue]="d.id">{{ d.prenom }} {{ d.nom }}</option> }
        </select></label>
        <label>Centre <select name="centre" [(ngModel)]="centreId">
          @for (c of centres; track c.id) { <option [ngValue]="c.id">{{ c.nom }}</option> }
        </select></label>
        <button class="principal" [disabled]="!donneurId || !centreId">Enregistrer le don</button>
        <button type="button" (click)="associer()" [disabled]="!donneurId || !centreId">Ajouter aux favoris</button>
      </form>
    </section>
    <section class="carte">
      <h2>Ajouter un donneur</h2>
      <form #f="ngForm" (ngSubmit)="ajouter()">
        <label>Prénom <input name="prenom" [(ngModel)]="nouveau.prenom" required></label>
        <label>Nom <input name="nom" [(ngModel)]="nouveau.nom" required></label>
        <label>Email <input name="email" type="email" [(ngModel)]="nouveau.email" required email></label>
        <label>Téléphone <input name="tel" [(ngModel)]="nouveau.telephone"></label>
        <label>Ville <input name="ville" [(ngModel)]="nouveau.ville" required></label>
        <label>Groupe sanguin <select name="groupe" [(ngModel)]="nouveau.groupeSanguin" required>@for (g of groupes; track g) { <option [value]="g">{{ libelle(g) }}</option> }</select></label>
        <button class="principal" [disabled]="f.invalid">Ajouter le donneur</button>
      </form>
    </section>
    <section class="carte">
      <h2>Centres de collecte</h2>
      <ul class="liste">@for (c of centres; track c.id) { <li>{{ c.nom }} <small>{{ c.ville }}</small></li> }</ul>
      <br>
      <form #c="ngForm" (ngSubmit)="ajouterCentre()">
        <label>Nom du centre <input name="cnom" [(ngModel)]="centre.nom" required></label>
        <label>Ville <input name="cville" [(ngModel)]="centre.ville" required></label>
        <button [disabled]="c.invalid">Ajouter le centre</button>
      </form>
    </section>
    </div>
  `,
})
export class AdminDonneursPage implements OnInit {
  private api = inject(Api);
  groupes = GROUPES;
  libelle = libelle;
  page?: Page<Donneur>;
  numero = 0;
  centres: Centre[] = [];
  nouveau: Donneur = { nom: '', prenom: '', email: '', ville: '', groupeSanguin: 'O_POS' };
  centre: Centre = { nom: '', ville: '' };
  donneurId?: number;
  centreId?: number;

  ngOnInit() {
    this.charger(0);
    this.chargerCentres();
  }

  /** Charge une page de 10 donneurs. */
  charger(numero: number) {
    this.api.get<Page<Donneur>>(`/donneur-service/api/donneur?page=${numero}&size=10`)
      .subscribe({ next: (p) => { this.page = p; this.numero = numero; }, error: this.api.erreur });
  }

  /** Charge les centres de collecte. */
  chargerCentres() {
    this.api.get<Centre[]>('/centre-service/api/centre')
      .subscribe({ next: (c) => (this.centres = c), error: this.api.erreur });
  }

  /** Ajoute un donneur. */
  ajouter() {
    this.api.post('/donneur-service/api/donneur', this.nouveau)
      .subscribe({ next: () => { this.api.ok('Donneur ajouté'); this.charger(this.numero); }, error: this.api.erreur });
  }

  /** Enregistre un don : le backend ajoute la poche au stock. */
  don() {
    this.api.post(`/donneur-service/api/don?donneurId=${this.donneurId}&centreId=${this.centreId}`).subscribe({
      next: () => { this.api.ok('Don enregistré, poche ajoutée au stock'); this.charger(this.numero); },
      error: this.api.erreur,
    });
  }

  /** Ajoute un centre aux favoris du donneur choisi. */
  associer() {
    this.api.post(`/donneur-service/api/donneur/${this.donneurId}/centre/${this.centreId}`)
      .subscribe({ next: () => this.charger(this.numero), error: this.api.erreur });
  }

  /** Crée un centre de collecte. */
  ajouterCentre() {
    this.api.post('/centre-service/api/centre', this.centre)
      .subscribe({ next: () => this.chargerCentres(), error: this.api.erreur });
  }
}
