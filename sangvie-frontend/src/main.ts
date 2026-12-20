import { bootstrapApplication } from '@angular/platform-browser';
import { App } from './app/app';
import { appConfig } from './app/app.config';
import { keycloak } from './app/auth';

// La connexion (ou l'inscription) se fait sur la page Keycloak avant d'afficher l'application
keycloak
  .init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })
  .then(() => bootstrapApplication(App, appConfig))
  .catch((err) => {
    console.error(err);
    document.body.textContent = 'Keycloak est inaccessible : démarrez-le puis rechargez la page.';
  });
