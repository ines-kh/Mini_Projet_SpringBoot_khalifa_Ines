import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Api, Demande, GROUPES, Hopital, SEUIL_STOCK, famille, libelle } from '../api';

/** Tableau de bord de l'hôpital : ses demandes et le sang compatible disponible. */
@Component({
  imports: [RouterLink],
  template: `
    <div class="t-page">
      <header class="t-heros">
        <div class="t-mot">
          <h1>{{ hopital?.nom || 'Mon hôpital' }}</h1>
          <p>{{ hopital?.ville }} — chaque demande peut sauver une vie.</p>
          <div class="t-boutons"><a class="t-bouton plein" routerLink="/hopital">+ Nouvelle demande</a><a class="t-bouton" routerLink="/hopital">Mes demandes</a></div>
        </div>
        <div class="t-anneau" [style.--p]="reserve()"><div><strong>{{ reserve() }}%</strong><small>compatibilité</small></div></div>
      </header>
      <div class="t-stats">
        <div class="t-stat"><span>⏳</span><strong>{{ compter('EN_ATTENTE') }}</strong><small>Demandes en attente</small></div>
        <div class="t-stat"><span>🚑</span><strong>{{ urgentes }}</strong><small>Urgentes en attente</small></div>
        <div class="t-stat"><span>✅</span><strong>{{ compter('SATISFAITE') }}</strong><small>Demandes satisfaites</small></div>
        <div class="t-stat"><span>⚠️</span><strong>{{ faibles.length }}</strong><small>Groupes en stock faible</small></div>
      </div>
      <section class="carte">
        <h2>Poches compatibles par groupe de patient</h2>
        <div class="t-poches">
          @for (g of groupes; track g) {
            <div class="t-poche" [class.bas]="(stock[g] || 0) < seuil">
              <div class="t-sac"><i [style.height.%]="niveau(g)"></i><strong>{{ stock[g] || 0 }}</strong></div>
              <span>{{ libelle(g) }}</span>
            </div>
          }
        </div>
        <p class="sous-titre">Chaque poche est pleine à partir de {{ seuil }} unités.</p>
      </section>
      <section class="carte">
        <h2>Dernières demandes</h2>
        <ul class="t-fil">
          @for (d of demandes.slice(0, 5); track d.id) {
            <li [class.urgente]="d.urgente">
              <span class="groupe">{{ libelle(d.groupe) }}</span> {{ d.quantite }} poche(s)
              <span class="badge {{ d.statut }}">{{ d.statut.replace('_', ' ') }}</span>
              <small>{{ d.dateDemande }}</small>
            </li>
          } @empty { <li class="vide">Aucune demande pour le moment.</li> }
        </ul>
      </section>
    </div>
  `,
})
export class TableauHopitalPage implements OnInit {
  private api = inject(Api);
  groupes = GROUPES;
  seuil = SEUIL_STOCK;
  libelle = libelle;
  famille = famille;
  hopital?: Hopital;
  demandes: Demande[] = [];
  urgentes = 0;
  /** Poches compatibles disponibles pour chaque groupe de patient. */
  stock: Record<string, number> = {};
  faibles: string[] = [];

  /** Nombre de demandes ayant ce statut. */
  compter(statut: string) { return this.demandes.filter((d) => d.statut === statut).length; }

  /** Remplissage d'une poche dessinée, de 0 à 100 %. */
  niveau(g: string) { return Math.min(100, (100 * (this.stock[g] ?? 0)) / SEUIL_STOCK); }

  /** Remplissage moyen, chaque groupe comptant au plus jusqu'au seuil. */
  reserve() { return Math.round(GROUPES.reduce((s, g) => s + this.niveau(g), 0) / GROUPES.length); }

  /** Charge l'hôpital, ses demandes et le stock de chaque groupe. */
  ngOnInit() {
    this.api.get<Hopital>('/hopital-service/api/hopital/moi')
      .subscribe({ next: (h) => (this.hopital = h), error: this.api.erreur });
    this.api.get<Demande[]>('/demande-service/api/demande/moi').subscribe({
      next: (liste) => {
        this.urgentes = liste.filter((d) => d.urgente && d.statut === 'EN_ATTENTE').length;
        // les plus récentes d'abord
        this.demandes = [...liste].sort((a, b) => b.dateDemande.localeCompare(a.dateDemande));
      },
      error: this.api.erreur,
    });
    GROUPES.forEach((g) =>
      this.api.get<{ disponibles: number }>(`/stock-service/api/stock/disponibilite?groupe=${g}`).subscribe({
        next: (r) => {
          this.stock[g] = r.disponibles;
          this.faibles = GROUPES.filter((x) => this.stock[x] !== undefined && this.stock[x] < SEUIL_STOCK);
        },
        error: this.api.erreur,
      }));
  }
}
