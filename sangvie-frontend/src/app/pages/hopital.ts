import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Demande, GROUPES, libelle } from '../api';

/** Demandes de sang de l'hôpital connecté. */
@Component({
  imports: [FormsModule],
  template: `
    <div class="h-page s-page fond-donneurs">
      <header class="h-banniere">
        <div>
          <h1>Mes demandes de sang</h1>
          <p>Demandez des poches : elles sont réservées tout de suite si le stock suffit.</p>
        </div>
        <svg viewBox="0 0 260 90" aria-hidden="true">
          <path class="pouls" d="M0 50h90l10-18 12 40 14-58 12 48 8-12h60"/>
          <path class="goutte-g" d="M228 10c-14 19-25 32-25 46a25 25 0 0 0 50 0c0-14-11-27-25-46z"/>
        </svg>
      </header>

      <div class="h-stats">
        <div class="h-stat"><span class="h-rond"><svg viewBox="0 0 24 24" class="ico"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg></span><div><strong>{{ demandes.length }}</strong><span>Demandes</span></div></div>
        <div class="h-stat"><span class="h-rond">✓</span><div><strong>{{ compter('SATISFAITE') }}</strong><span>Satisfaites</span></div></div>
        <div class="h-stat"><span class="h-rond">⏳</span><div><strong>{{ compter('EN_ATTENTE') }}</strong><span>En attente</span></div></div>
        <div class="h-stat"><span class="h-rond">✕</span><div><strong>{{ compter('ANNULEE') }}</strong><span>Annulées</span></div></div>
      </div>

      <div class="h-grille">
        <div>
          <section class="carte h-demande">
            <div class="h-titre"><svg viewBox="0 0 24 24" class="ico"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg><div><h2>Nouvelle demande de sang</h2><small>Remplissez les informations de la demande</small></div></div>
            <div class="h-corps">
              <form (ngSubmit)="demander()">
                <label>Groupe sanguin <select name="groupe" [(ngModel)]="groupe">@for (g of groupes; track g) { <option [value]="g">{{ libelle(g) }}</option> }</select></label>
                <label>Nombre de poches
                  <span class="h-compteur">
                    <input name="quantite" type="number" min="1" max="20" [(ngModel)]="quantite">
                    <button type="button" aria-label="Moins" (click)="quantite = quantite > 1 ? quantite - 1 : 1">−</button>
                    <button type="button" aria-label="Plus" (click)="quantite = quantite < 20 ? quantite + 1 : 20">+</button>
                  </span>
                </label>
                <label class="h-interrupteur"><span>Demande urgente</span><input name="urgente" type="checkbox" [(ngModel)]="urgente"></label>
                <button class="principal">➤ Envoyer la demande</button>
              </form>
              <svg class="h-poche" viewBox="0 0 120 170" aria-hidden="true">
                <circle cx="60" cy="14" r="9" fill="none" stroke="#e7a3ad" stroke-width="5"/>
                <rect x="22" y="22" width="76" height="104" rx="16" fill="#f6c9cf"/>
                <path d="M22 52h76v58a16 16 0 0 1-16 16H38a16 16 0 0 1-16-16z" fill="#c8102e"/>
                <path d="M52 68h16v14h14v16H68v14H52V98H38V82h14z" fill="#fff"/>
                <path d="M60 126v40" stroke="#c8102e" stroke-width="5" fill="none"/>
              </svg>
            </div>
          </section>

          <section class="carte">
            <div class="h-titre"><svg viewBox="0 0 24 24" class="ico"><path d="M12 2C8 7.5 5 11.3 5 15a7 7 0 0 0 14 0c0-3.7-3-7.5-7-13z"/></svg><div><h2>Vérifier la disponibilité</h2><small>Poches compatibles avec le patient</small></div></div>
            <form (ngSubmit)="verifier()">
              <label>Groupe du patient <select name="recherche" [(ngModel)]="recherche" (ngModelChange)="disponibles = undefined">@for (g of groupes; track g) { <option [value]="g">{{ libelle(g) }}</option> }</select></label>
              <button>Vérifier</button>
            </form>
            @if (disponibles !== undefined) { <p><span class="badge" [class.DISPONIBLE]="disponibles" [class.EXPIREE]="!disponibles">{{ disponibles }} poche(s) compatible(s)</span></p> }
          </section>
        </div>

        <section class="carte">
          <div class="h-titre"><span class="h-horloge">↺</span><div><h2>Historique des demandes</h2></div></div>
      <div class="table"><table>
        <thead><tr><th>Date</th><th>Groupe</th><th>Poches</th><th>Priorité</th><th>Statut</th><th>Actions</th></tr></thead>
        <tbody>
          @for (d of demandes; track d.id) {
            <tr>
              <td>{{ d.dateDemande }}</td><td><span class="groupe">{{ libelle(d.groupe) }}</span></td><td>{{ d.quantite }}</td>
              <td>@if (d.urgente) { <span class="badge urgent">Urgente</span> } @else { <span class="badge">Normale</span> }</td>
              <td>
                <span class="badge {{ d.statut }}">{{ d.statut.replace('_', ' ') }}</span>
                @if (d.statut === 'EN_ATTENTE') { <small> {{ d.pochesDisponibles === null ? 'stock indisponible' : d.pochesDisponibles + ' disponible(s)' }}</small> }
              </td>
              <td>
                @if (d.statut === 'EN_ATTENTE') { <button class="petit" (click)="action(d.id, 'relancer')">Relancer</button> }
                @if (d.statut !== 'ANNULEE') { <button class="petit" (click)="action(d.id, 'annuler')">Annuler</button> }
              </td>
            </tr>
          } @empty { <tr><td colspan="6" class="vide">Aucune demande pour le moment.</td></tr> }
        </tbody>
      </table></div>
        </section>
      </div>
    </div>
  `,
})
export class HopitalPage implements OnInit {
  private api = inject(Api);
  groupes = GROUPES;
  libelle = libelle;
  demandes: Demande[] = [];
  recherche = 'O_POS';
  disponibles?: number;
  groupe = 'O_POS';
  quantite = 1;
  urgente = false;

  /** Nombre de demandes ayant ce statut. */
  compter(statut: string) { return this.demandes.filter((d) => d.statut === statut).length; }

  ngOnInit() { this.charger(); }

  /** Recharge l'historique des demandes. */
  charger() {
    this.api.get<Demande[]>('/demande-service/api/demande/moi')
      .subscribe({ next: (d) => (this.demandes = d), error: this.api.erreur });
  }

  /** Cherche les poches compatibles avec le patient. */
  verifier() {
    this.api.get<{ disponibles: number }>(`/stock-service/api/stock/disponibilite?groupe=${this.recherche}`)
      .subscribe({ next: (r) => (this.disponibles = r.disponibles), error: this.api.erreur });
  }

  /** Envoie une nouvelle demande et affiche le résultat. */
  demander() {
    const corps = { groupe: this.groupe, quantite: this.quantite, urgente: this.urgente };
    this.api.post<Demande>('/demande-service/api/demande/moi', corps).subscribe({
      next: (d) => {
        this.api.ok(d.statut === 'SATISFAITE' ? 'Poches réservées' : 'Stock insuffisant : les donneurs compatibles sont alertés');
        this.charger();
      },
      error: this.api.erreur,
    });
  }

  /** Relance ou annule une demande. */
  action(id: number, nom: 'relancer' | 'annuler') {
    this.api.put(`/demande-service/api/demande/moi/${id}/${nom}`)
      .subscribe({ next: () => this.charger(), error: this.api.erreur });
  }
}
