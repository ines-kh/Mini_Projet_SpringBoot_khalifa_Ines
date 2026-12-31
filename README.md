# SangVie — Guide d'utilisation

SangVie est une application de **don de sang urgent**. Un hôpital demande des poches de sang :
si le stock suffit, elles sont réservées ; sinon, les donneurs compatibles sont alertés par email.

1. [Installation et démarrage](#prérequis)
2. [Se connecter](#se-connecter)
3. [Administrateur](#guide-de-ladministrateur), [hôpital](#guide-de-lhôpital), [donneur](#guide-du-donneur)
4. [Scénario de démonstration](#scénario-de-démonstration)
5. [Problèmes fréquents](#problèmes-fréquents)
6. [Informations techniques](#informations-techniques)

## Contenu du dépôt

- [`ms-app-sangvie`](ms-app-sangvie) : les microservices Spring Boot.
- [`sangvie-frontend`](sangvie-frontend) : l’interface Angular.

## Prérequis

JDK 17, MySQL de XAMPP (utilisateur `root`), Keycloak sur le port 8087, Docker, Node.js.

## Démarrage

1. Démarrer MySQL dans XAMPP (les bases `bd_*` sont créées automatiquement).
2. Dans le dossier `ms-app-sangvie` : `docker compose up -d` (RabbitMQ, et Mailpit pour lire les emails sur http://localhost:8025).
3. Copier `ms-app-sangvie/keycloak/realm-sangvie.json` dans le dossier `data/import` de Keycloak, puis
   `bin\kc.bat start-dev --import-realm`.
4. Ouvrir le dossier `ms-app-sangvie` dans IntelliJ et lancer dans l'ordre : config, discovery, gateway, puis les autres.
5. Dans le dossier `sangvie-frontend` (VS Code) : `npm install` puis `npm start`, ouvrir http://localhost:4200.

## Comptes de démonstration (environnement local uniquement)

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| admin | admin123 | ADMIN |
| hopital | hopital123 | HOPITAL |
| donneur | donneur123 | DONNEUR |
| donneur2 (Amal Trabelsi, à créer par inscription) | donneur123 | DONNEUR |

Une inscription sur la page de connexion crée un compte DONNEUR.

## Se connecter

Ouvrir http://localhost:4200 : la page de connexion Keycloak s'affiche. Après la connexion, chaque
utilisateur arrive dans son espace. Le bouton **Quitter** (menu de gauche) déconnecte.

## Guide de l'administrateur

| Menu | Actions |
|---|---|
| Tableau de bord | voir les réserves par groupe, les poches par état et les demandes en attente |
| Donneurs et dons | ajouter un donneur, enregistrer un don (donneur + centre), ajouter un centre de collecte |
| Stock de sang | voir les poches, ajouter une poche, marquer une poche réservée comme utilisée |
| Demandes et hôpitaux | suivre les dernières demandes, ajouter un hôpital partenaire |
| Campagnes | créer une campagne et voir les inscrits |

L'**email du compte** saisi pour un hôpital doit être celui de son utilisateur dans Keycloak.
Un don n'est accepté que 90 jours après le précédent.

## Guide de l'hôpital

1. **Tableau de bord** : voir les poches compatibles par groupe de patient.
2. **Mes demandes** → *Vérifier la disponibilité* (facultatif).
3. *Nouvelle demande de sang* : choisir le groupe et le nombre de poches, puis **Envoyer la demande**.
4. Suivre le statut dans l'historique :

| Statut | Signification |
|---|---|
| SATISFAITE | les poches sont réservées |
| EN_ATTENTE | stock insuffisant, les donneurs compatibles sont alertés |
| ANNULEE | la demande est annulée, les poches sont libérées |

**Relancer** retente la réservation d'une demande en attente ; **Annuler** annule la demande.

## Guide du donneur

1. Créer un compte depuis la page de connexion (*inscription*).
2. **Mon espace donneur** : compléter le profil (dont le groupe sanguin), puis **Enregistrer**.
3. Consulter **Mes alertes** et **Mes dons**.
4. **Campagnes** : *M'inscrire* ou *Me désinscrire*.

## Scénario de démonstration

1. Avec le compte hôpital, demander plus de poches que le stock (exemple : 5 poches O+).
2. La demande reste **EN_ATTENTE**.
3. La console de `notification-service` affiche « Nouvelle alerte de sang reçue ! ».
4. Les emails apparaissent dans Mailpit : http://localhost:8025.
5. Un donneur compatible retrouve l'alerte dans **Mes alertes**.

## Problèmes fréquents

| Problème | Solution |
|---|---|
| Erreur 404 sur les appels | vérifier que `discovery-service` est lancé (http://localhost:8761), attendre une minute |
| « Keycloak est inaccessible » | démarrer Keycloak sur le port 8087, puis recharger la page |
| Aucun email dans Mailpit | un email part seulement si le stock est insuffisant |
| Emails disparus | Mailpit vide sa boîte au redémarrage ; les notifications restent dans la base |
| RabbitMQ ou Mailpit injoignable | ouvrir Docker Desktop puis Dans le dossier `ms-app-sangvie` : `docker compose up -d` |

## Informations techniques

### Microservices

Chaque service est un projet Maven indépendant, avec son propre `pom.xml` (dossier mère sans `pom.xml`).

| Dossier | Port | Rôle |
|---|---|---|
| config-service | 9999 | configuration centralisée |
| discovery-service | 8761 | Eureka |
| gateway-service | 8888 | point d'entrée, routage dynamique, sécurité |
| donneur-service | 8081 | donneurs, dons et campagnes |
| stock-service | 8082 | poches de sang |
| demande-service | 8083 | demandes de sang |
| notification-service | 8084 | emails et notifications |
| hopital-service | 8085 | hôpitaux |
| centre-service | 8086 | centres de collecte |

### Rôles (comme au TP5)

Chaque rôle du realm est associé à un rôle du client `sangvie-auth` :
ADMIN → client_admin, HOPITAL → client_hopital, DONNEUR → client_donneur, SERVICE → client_service.
Le code contrôle les rôles client avec `@PreAuthorize`.

### Swagger

http://localhost:8081/swagger-ui.html (puis 8082 à 8086). Bouton **Authorize** : coller un jeton obtenu par
`POST http://localhost:8087/realms/springboot-ms-sangvie/protocol/openid-connect/token`
(`grant_type=password`, `client_id=sangvie-auth`, `username`, `password`).

### Envoi d'emails réels

Définir `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_AUTH=true`, `MAIL_TLS=true`
avant de lancer notification-service. Aucun mot de passe n'est écrit dans le code.
