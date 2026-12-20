import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Api, Demande, GROUPES, Page, Poche, SEUIL_STOCK, famille, libelle } from '../api';

/** Tableau de bord de l'administrateur : tous les chiffres sont calculés ici, à partir des listes. */
@Component({
  imports: [RouterLink],
  template: `
    <div class="t-page">
      <header class="t-heros">
        <div class="t-mot">
          <h1>Bonjour 👋</h1>
          <p>Voici le pouls de la banque de sang aujourd’hui.</p>
          <div class="t-boutons"><a class="t-bouton plein" routerLink="/admin/campagnes">+ Nouvelle collecte</a><a class="t-bouton" routerLink="/admin/stock">Gérer le stock</a><a class="t-bouton" routerLink="/admin/donneurs">{{ donneurs }} donneur(s)</a><a class="t-bouton" routerLink="/admin/demandes">Demandes</a></div>
        </div>
        <div class="t-anneau" [style.--p]="reserve()"><div><strong>{{ reserve() }}%</strong><small>des réserves</small></div></div>
      </header>
      <div class="t-stats">
        <div class="t-stat"><span>🩸</span><strong>{{ disponibles.length }}</strong><small>Poches disponibles</small></div>
        <div class="t-stat"><span>⏳</span><strong>{{ bientotExpirees }}</strong><small>Expirent dans 7 jours</small></div>
        <div class="t-stat"><span>🚑</span><strong>{{ enAttente.length }}</strong><small>Demandes en attente</small></div>
        <div class="t-stat"><span>⚠️</span><strong>{{ faibles.length }}</strong><small>Groupes en stock faible</small></div>
      </div>
      <section class="carte">
        <h2>Nos réserves</h2>
        <div class="t-poches">
          @for (g of groupes; track g) {
            <div class="t-poche" [class.bas]="(resume[g] || 0) < seuil">
              <div class="t-sac"><i [style.height.%]="niveau(g)"></i><strong>{{ resume[g] || 0 }}</strong></div>
              <span>{{ libelle(g) }}</span>
            </div>
          }
        </div>
        <p class="sous-titre">Chaque poche est pleine à partir de {{ seuil }} unités.</p>
      </section>
      <div class="deux">
        <section class="carte">
          <h2>Poches par état</h2>
          <div class="t-etats">
            <div class="t-camembert" [style.background]="camembert()"><div>{{ poches.length }}<small>poches</small></div></div>
            <ul class="liste">
              <li><span><b style="background:#c8102e"></b>Disponibles</span><strong>{{ disponibles.length }}</strong></li>
              <li><span><b style="background:#f59e0b"></b>Réservées</span><strong>{{ compter('RESERVEE') }}</strong></li>
              <li><span><b style="background:#12b76a"></b>Utilisées</span><strong>{{ compter('UTILISEE') }}</strong></li>
              <li><span><b style="background:#98a2b3"></b>Expirées</span><strong>{{ compter('EXPIREE') }}</strong></li>
            </ul>
          </div>
        </section>
        <section class="carte">
          <h2>Urgences et demandes en attente</h2>
          <ul class="t-fil">
            @for (d of enAttente.slice(0, 6); track d.id) {
              <li [class.urgente]="d.urgente">
                <strong>{{ d.hopital.nom }}</strong> <span class="groupe">{{ libelle(d.groupe) }}</span> × {{ d.quantite }}
                @if (d.urgente) { <span class="badge urgent">Urgente</span> }
                <small>{{ d.dateDemande }}</small>
              </li>
            } @empty { <li class="vide">Aucune demande en attente.</li> }
          </ul>
        </section>
      </div>
    </div>
  `,
})
export class TableauAdminPage implements OnInit {
  private api = inject(Api);
  groupes = GROUPES;
  seuil = SEUIL_STOCK;
  libelle = libelle;
  famille = famille;
  poches: Poche[] = [];
  disponibles: Poche[] = [];
  resume: Record<string, number> = {};
  faibles: string[] = [];
  bientotExpirees = 0;
  enAttente: Demande[] = [];
  donneurs = 0;
  /** Évite d'afficher l'alerte avant d'avoir reçu le stock. */
  charge = false;

  /** Nombre de poches ayant ce statut. */
  compter(statut: string) { return this.poches.filter((p) => p.statut === statut).length; }

  /** Remplissage d'une poche dessinée, de 0 à 100 %. */
  niveau(g: string) { return Math.min(100, (100 * (this.resume[g] ?? 0)) / SEUIL_STOCK); }

  /** Remplissage moyen des réserves, chaque groupe comptant au plus jusqu'au seuil. */
  reserve() { return Math.round(GROUPES.reduce((s, g) => s + this.niveau(g), 0) / GROUPES.length); }

  /** Dégradé CSS qui dessine la répartition des poches par état. */
  camembert() {
    const total = Math.max(1, this.poches.length);
    const couleurs = { DISPONIBLE: '#c8102e', RESERVEE: '#f59e0b', UTILISEE: '#12b76a', EXPIREE: '#98a2b3' };
    let fin = 0;
    const parts = Object.entries(couleurs).map(([statut, couleur]) => {
      const debut = fin;
      fin += (100 * this.compter(statut)) / total;
      return `${couleur} ${debut}% ${fin}%`;
    });
    return `conic-gradient(${parts.join(', ')}, #f2f4f7 ${fin}% 100%)`;
  }

  /** Charge les poches, les demandes et le nombre de donneurs. */
  ngOnInit() {
    this.api.get<Page<Poche>>('/stock-service/api/poche?page=0&size=1000')
      .subscribe({ next: (p) => this.calculer(p.content), error: this.api.erreur });
    this.api.get<Page<Demande>>('/demande-service/api/demande?page=0&size=1000').subscribe({
      // les urgentes d'abord
      next: (p) => (this.enAttente = p.content.filter((d) => d.statut === 'EN_ATTENTE')
        .sort((a, b) => Number(b.urgente) - Number(a.urgente))),
      error: this.api.erreur,
    });
    this.api.get<Page<unknown>>('/donneur-service/api/donneur?page=0&size=1')
      .subscribe({ next: (p) => (this.donneurs = p.totalElements), error: this.api.erreur });
  }

  /** Calcule les chiffres affichés à partir de la liste des poches. */
  private calculer(poches: Poche[]) {
    this.poches = poches;
    this.disponibles = poches.filter((p) => p.statut === 'DISPONIBLE');
    this.resume = {};
    this.disponibles.forEach((p) => (this.resume[p.groupe] = (this.resume[p.groupe] ?? 0) + 1));
    this.faibles = GROUPES.filter((g) => (this.resume[g] ?? 0) < SEUIL_STOCK);
    const limite = new Date(Date.now() + 7 * 24 * 3600 * 1000).toISOString().slice(0, 10);
    this.bientotExpirees = this.disponibles.filter((p) => p.dateExpiration <= limite).length;
    this.charge = true;
  }
}
