import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { API } from './auth';

/** Les 8 groupes sanguins, avec les mêmes noms que dans le backend. */
export const GROUPES = ['O_NEG', 'O_POS', 'A_NEG', 'A_POS', 'B_NEG', 'B_POS', 'AB_NEG', 'AB_POS'];
/** Affichage lisible d'un groupe : O_POS devient O+. */
export const libelle = (g: string) => g.replace('_POS', '+').replace('_NEG', '-');

/** Famille d'un groupe (A, B, AB ou O), pour la couleur de sa case. */
export const famille = (g: string) => g.split('_')[0];
/** En dessous de ce nombre de poches, le stock est considéré comme faible. */
export const SEUIL_STOCK = 5;

// Types des données échangées avec l'API
export interface Page<T> { content: T[]; totalPages: number; totalElements: number; number: number; }
export interface Donneur {
  id?: number; nom: string; prenom: string; email?: string; telephone?: string; ville: string;
  groupeSanguin: string; dateDernierDon?: string; centres?: string[];
}
export interface Centre { id?: number; nom: string; ville: string; }
export interface Campagne {
  id?: number; titre: string; lieu: string; dateCampagne: string; inscrits?: number; inscrit?: boolean;
}
export interface Don { id: number; dateDon: string; centre: string; }
export interface Poche { id: number; groupe: string; dateCollecte: string; dateExpiration: string; statut: string; }
export interface Hopital { id?: number; nom: string; ville: string; telephone?: string; email: string; }
export interface Demande {
  id: number; hopital: Hopital; groupe: string; quantite: number; urgente: boolean;
  statut: string; dateDemande: string; pochesDisponibles?: number;
}
export interface Notification { id: number; sujet: string; message: string; dateEnvoi: string; }

/** Tous les appels passent par le Gateway : /nom-du-service/api/... */
@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  /** Message affiché en haut de la page (succès ou erreur). */
  readonly message = signal('');
  readonly echec = signal(false);

  // Les 4 méthodes HTTP : l'adresse du Gateway est ajoutée devant le chemin
  get<T>(url: string) { return this.http.get<T>(API + url); }
  post<T>(url: string, body: unknown = {}) { return this.http.post<T>(API + url, body); }
  put<T>(url: string, body: unknown = {}) { return this.http.put<T>(API + url, body); }

  delete<T>(url: string) { return this.http.delete<T>(API + url); }

  /** Affiche un message de succès. */
  ok(texte: string) { this.afficher(texte, false); }
  /** Affiche le message envoyé par le backend, sinon le code HTTP. */
  erreur = (e: HttpErrorResponse) => this.afficher((typeof e.error === 'string' && e.error) || e.error?.detail || `Erreur ${e.status}`, true);

  /** La notification disparaît seule après quelques secondes. */
  private afficher(texte: string, echec: boolean) {
    this.echec.set(echec);
    this.message.set(texte);
    setTimeout(() => this.message() === texte && this.message.set(''), 5000);
  }
}
