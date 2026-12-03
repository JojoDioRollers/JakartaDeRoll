# JakartaDeRoll

Application d'aide aux jeux de rôle : un **Game Master** (GM) gère sa campagne, les **joueurs** y créent leurs personnages et lancent les dés.

Spring Boot 3.5 · Spring Data JPA · Thymeleaf · Tailwind CSS · H2

## Lancer le projet

Prérequis : **Java 17** ou plus (Maven est fourni par le wrapper).

```bash
.\mvnw.cmd spring-boot:run     # Windows
./mvnw spring-boot:run         # Linux, macOS, Git Bash
```

- Application : http://localhost:8080
- Comptes de démo (mot de passe `1234`) : `sorcero` (GM), `lyra` et `thorin` (joueurs)
- Base H2 : http://localhost:8080/h2-console, URL `jdbc:h2:file:./data/jakartaderoll`, utilisateur `sa`, sans mot de passe

## Fonctionnalités

| Fonctionnalité | Qui | Web | API |
|---|---|:-:|:-:|
| Inscription | tous |
| Connexion, déconnexion | tous |
| Créer une campagne (on en devient le GM) | connecté |
| Modifier, supprimer une campagne | GM |
| Rechercher, ajouter, retirer des joueurs | GM |
| Créer un personnage et sa fiche | membre |
| Modifier, supprimer un personnage | GM |
| Gérer les sessions et les présences | GM |
| Gérer les événements, leurs sessions et leurs personnages | GM |
| Consulter et rechercher dans l'historique | membre |
| Lancer les dés, tester un personnage | membre | 

« Membre » = joueur de la campagne ou GM. Le lancer de dés libre de l'API demande seulement d'être connecté.

## API (Postman)

1. Base : `http://localhost:8080`
2. Envoyer d'abord `POST /api/auth/login` : Postman garde le cookie de session.
3. Corps en **Body > raw > JSON**. Remplacer `{id}` par un id existant.

| Méthode | URL | Corps JSON | Code |
|---|---|---|---|
| POST | `/api/auth/login` | `{"username":"sorcero","password":"1234"}` | 200 |
| POST | `/api/auth/logout` | | 200 |
| **Campagnes** | | | |
| GET | `/api/campaigns` | | 200 |
| GET | `/api/campaigns/{id}` | | 200 |
| POST | `/api/campaigns` | `{"name":"Test","description":"..."}` | 201 |
| PUT | `/api/campaigns/{id}` | idem | 200 |
| DELETE | `/api/campaigns/{id}` | | 200 |
| **Personnages** | | | |
| GET | `/api/characters/campaign/{campaignId}` | | 200 |
| GET | `/api/characters/{id}` | | 200 |
| POST | `/api/characters/campaign/{campaignId}` | `{"name":"Nyx","description":"Voleuse","notes":""}` | 201 |
| PUT | `/api/characters/{id}` | idem | 200 |
| DELETE | `/api/characters/{id}` | | 204 |
| **Sessions** | | | |
| GET | `/api/sessions/campaign/{campaignId}` | | 200 |
| GET | `/api/sessions/{id}` | | 200 |
| POST | `/api/sessions/campaign/{campaignId}` | `{"date":"2026-12-19","description":"..."}` | 201 |
| PUT | `/api/sessions/{id}` | idem | 200 |
| DELETE | `/api/sessions/{id}` | | 204 |
| POST | `/api/sessions/{id}/players/{playerId}` | | 200 |
| DELETE | `/api/sessions/{id}/players/{playerId}` | | 204 |
| **Événements** | | | |
| GET | `/api/events/campaign/{campaignId}` | | 200 |
| GET | `/api/events/campaign/{campaignId}/search?text=portes` | | 200 |
| GET | `/api/events/{id}` | | 200 |
| POST | `/api/events/campaign/{campaignId}?sessionId=1` | `{"name":"Embuscade","description":"..."}` | 201 |
| PUT | `/api/events/{id}?sessionId=1` | idem | 200 |
| DELETE | `/api/events/{id}` | | 204 |
| POST | `/api/events/{id}/characters/{characterId}` | | 204 |
| DELETE | `/api/events/{id}/characters/{characterId}` | | 204 |
| **Dés** | | | |
| POST | `/api/dice/roll?count=2&faces=20` | | 200 |
| POST | `/api/dice/check?characterGameId=1&ability=Perception&difficulty=100` | | 200 |

- `sessionId` est facultatif et peut être répété. Sans lui, un PUT retire toutes les sessions de l'événement.
- `ability` : une compétence (`Perception`, `Climbing`…), une résistance (`FEAR`, `PHYSICAL`…), `ENDURANCE` ou `INITIATIVE`.
- Sans `sheet`, le personnage reçoit une fiche par défaut. Exemple de fiche complète : [ENDPOINTS.md](ENDPOINTS.md).
- Erreurs : `400` données invalides, `401` non connecté, `403` droits insuffisants, `404` introuvable.

## Documentation

- [ENDPOINTS.md](ENDPOINTS.md) : exemples détaillés et cas d'erreur à tester
- [promptDiagram.md](promptDiagram.md) : diagramme de classes et prompts des diagrammes
- [Modif.md](Modif.md) : modifications et problèmes corrigés
