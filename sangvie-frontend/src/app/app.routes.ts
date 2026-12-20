import { Routes } from '@angular/router';
import { roleGuard } from './auth';
import { AccueilPage } from './pages/accueil';
import { AdminDemandesPage } from './pages/admin-demandes';
import { AdminDonneursPage } from './pages/admin-donneurs';
import { AdminStockPage } from './pages/admin-stock';
import { CampagnesPage } from './pages/campagnes';
import { DonneurPage } from './pages/donneur';
import { HopitalPage } from './pages/hopital';
import { TableauAdminPage } from './pages/tableau-admin';
import { TableauHopitalPage } from './pages/tableau-hopital';

/** Une route par page ; roleGuard vérifie le rôle indiqué dans data. */
export const routes: Routes = [
  { path: '', component: AccueilPage },
  { path: 'admin/donneurs', component: AdminDonneursPage, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  { path: 'admin/stock', component: AdminStockPage, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  { path: 'admin/demandes', component: AdminDemandesPage, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  { path: 'hopital', component: HopitalPage, canActivate: [roleGuard], data: { role: 'HOPITAL' } },
  { path: 'donneur', component: DonneurPage, canActivate: [roleGuard], data: { role: 'DONNEUR' } },
  { path: 'admin/campagnes', component: CampagnesPage, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  { path: 'campagnes', component: CampagnesPage, canActivate: [roleGuard], data: { role: 'DONNEUR' } },
  { path: 'admin/tableau', component: TableauAdminPage, canActivate: [roleGuard], data: { role: 'ADMIN' } },
  { path: 'tableau-hopital', component: TableauHopitalPage, canActivate: [roleGuard], data: { role: 'HOPITAL' } },
  { path: '**', redirectTo: '' },
];
