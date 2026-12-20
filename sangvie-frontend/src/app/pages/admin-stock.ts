import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, GROUPES, Page, Poche, libelle } from '../api';

/** Gestion du stock de poches (administrateur). */
@Component({
  imports: [FormsModule],
  template: `
    <div class="s-page">
      <header class="s-entete">
        <div class="s-titre">
          <svg viewBox="0 0 24 24" class="s-goutte" aria-hidden="true"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg>
          <div><h1>Stock de sang</h1><p>Poches disponibles par groupe et suivi de chaque poche.</p></div>
        </div>
        <span class="s-slogan">Chaque goutte compte ♥</span>
      </header>

      <section class="carte">
        <h2>Disponibles par groupe</h2>
        <div class="s-groupes">
          @for (g of groupes; track g) {
            <div class="s-case" [class.plein]="resume[g]">
              <span>🩸 {{ libelle(g) }}</span><strong>{{ resume[g] || 0 }}</strong>
              <div class="s-barre"><i [style.width.%]="part(g)"></i></div>
            </div>
          }
        </div>
      </section>

      <section class="carte s-ajout">
        <div class="s-form">
          <h2>Ajouter une poche</h2>
          <form (ngSubmit)="ajouter()">
            <label>Groupe sanguin <select name="groupe" [(ngModel)]="groupe">@for (g of groupes; track g) { <option [value]="g">{{ libelle(g) }}</option> }</select></label>
            <label>Date de collecte <input name="date" type="date" [(ngModel)]="date" required></label>
            <button class="principal">+ Ajouter au stock</button>
          </form>
        </div>
        <svg class="s-poche" viewBox="0 0 120 150" aria-hidden="true">
          <circle cx="60" cy="14" r="9" fill="none" stroke="#e7a3ad" stroke-width="5"/>
          <rect x="22" y="22" width="76" height="104" rx="16" fill="#f6c9cf"/>
          <path d="M22 52h76v58a16 16 0 0 1-16 16H38a16 16 0 0 1-16-16z" fill="#c8102e"/>
          <path d="M52 68h16v14h14v16H68v14H52V98H38V82h14z" fill="#fff"/>
          <path d="M60 126v24" stroke="#c8102e" stroke-width="5"/>
        </svg>
      </section>

      <section class="carte">
        <h2>Toutes les poches</h2>
      <div class="table"><table>
        <thead><tr><th>N°</th><th>Groupe</th><th>Collecte</th><th>Expiration</th><th>Statut</th><th>Action</th></tr></thead>
        <tbody>
          @for (p of page?.content; track p.id) {
            <tr>
              <td>{{ p.id }}</td><td><span class="groupe">🩸 {{ libelle(p.groupe) }}</span></td><td>{{ p.dateCollecte }}</td>
              <td>{{ p.dateExpiration }}</td><td><span class="badge {{ p.statut }}">{{ p.statut }}</span></td>
              <td>@if (p.statut === 'RESERVEE') { <button class="petit" (click)="utiliser(p.id)">Marquer utilisée</button> } @else { — }</td>
            </tr>
          } @empty { <tr><td colspan="6" class="vide">Le stock est vide.</td></tr> }
        </tbody>
      </table></div>
      <div class="pagination">
        <button class="petit" (click)="charger(numero - 1)" [disabled]="numero === 0">Précédent</button>
        Page {{ numero + 1 }} / {{ page?.totalPages || 1 }}
        <button class="petit" (click)="charger(numero + 1)" [disabled]="numero + 1 >= (page?.totalPages ?? 1)">Suivant</button>
      </div>
      </section>
    </div>
  `,
})
export class AdminStockPage implements OnInit {
  private api = inject(Api);
  groupes = GROUPES;
  libelle = libelle;
  page?: Page<Poche>;
  numero = 0;
  /** Nombre de poches disponibles pour chaque groupe. */
  resume: Record<string, number> = {};
  groupe = 'O_POS';
  date = new Date().toISOString().slice(0, 10);

  /** Longueur de la barre : par rapport au groupe le plus fourni. */
  part(g: string) { return (100 * (this.resume[g] ?? 0)) / Math.max(1, ...Object.values(this.resume)); }

  ngOnInit() { this.charger(0); }

  /** Calcule le résumé par groupe puis charge la page du tableau. */
  charger(numero: number) {
    this.api.get<Page<Poche>>('/stock-service/api/poche?page=0&size=1000').subscribe((tout) => {
      this.resume = {};
      tout.content.filter((p) => p.statut === 'DISPONIBLE')
        .forEach((p) => (this.resume[p.groupe] = (this.resume[p.groupe] ?? 0) + 1));
    });
    this.api.get<Page<Poche>>(`/stock-service/api/poche?page=${numero}&size=10`)
      .subscribe({ next: (p) => { this.page = p; this.numero = numero; }, error: this.api.erreur });
  }

  /** Ajoute une poche collectée à la date choisie. */
  ajouter() {
    this.api.post('/stock-service/api/poche', { groupe: this.groupe, dateCollecte: this.date })
      .subscribe({ next: () => this.charger(0), error: this.api.erreur });
  }

  /** Marque une poche réservée comme utilisée. */
  utiliser(id: number) {
    this.api.put(`/stock-service/api/poche/${id}/utiliser`)
      .subscribe({ next: () => this.charger(this.numero), error: this.api.erreur });
  }
}
