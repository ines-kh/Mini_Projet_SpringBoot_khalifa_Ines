# SangVie — don de sang urgent (microservices)

Un hôpital demande des poches de sang. Le stock est vérifié en direct (OpenFeign) ; s'il est
insuffisant, un message RabbitMQ déclenche l'envoi d'emails aux donneurs compatibles.

## Microservices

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

## Prérequis

JDK 17, MySQL de XAMPP (utilisateur `root`), Keycloak sur le port 8087, Docker, Node.js.

## Démarrage

1. Démarrer MySQL dans XAMPP (les bases `bd_*` sont créées automatiquement).
2. `docker compose up -d` (RabbitMQ, et Mailpit pour lire les emails sur http://localhost:8025).
3. Copier `keycloak/realm-sangvie.json` dans le dossier `data/import` de Keycloak, puis
   `bin\kc.bat start-dev --import-realm`.
4. Ouvrir ce dossier dans IntelliJ et lancer dans l'ordre : config, discovery, gateway, puis les autres.
5. Dans le dossier `../sangvie-frontend` (VS Code) : `npm install` puis `npm start`, ouvrir http://localhost:4200.

## Comptes de démonstration (environnement local uniquement)

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| admin | admin123 | ADMIN |
| hopital | hopital123 | HOPITAL |
| donneur | donneur123 | DONNEUR |
| donneur2 (Amal Trabelsi, à créer par inscription) | donneur123 | DONNEUR |

Une inscription sur la page de connexion crée un compte DONNEUR.

## Rôles (comme au TP5)

Chaque rôle du realm est associé à un rôle du client `sangvie-auth` :
ADMIN → client_admin, HOPITAL → client_hopital, DONNEUR → client_donneur, SERVICE → client_service.
Le code contrôle les rôles client avec `@PreAuthorize`.

## Swagger

http://localhost:8081/swagger-ui.html (puis 8082 à 8086). Bouton **Authorize** : coller un jeton obtenu par
`POST http://localhost:8087/realms/springboot-ms-sangvie/protocol/openid-connect/token`
(`grant_type=password`, `client_id=sangvie-auth`, `username`, `password`).

## Envoi d'emails réels

Définir `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_AUTH=true`, `MAIL_TLS=true`
avant de lancer notification-service. Aucun mot de passe n'est écrit dans le code.
