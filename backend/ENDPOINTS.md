# Endpoints de l'API à tester

Base : `http://localhost:8080`. Toutes les réponses sont en JSON.

Il faut d'abord se connecter avec `POST /api/auth/login` : la réponse donne un cookie de session (`JSESSIONID`)
à renvoyer avec toutes les requêtes suivantes.

Comptes de démo (mot de passe `1234`) : `sorcero` (Game Master de la campagne 1), `lyra`, `thorin` (joueurs).

## Connexion

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| POST | `/api/auth/login` | `{"username": "sorcero", "password": "1234"}` | 200 |
| POST | `/api/auth/logout` | — | 200 |

## Campagnes

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| GET | `/api/campaigns` | — | 200 |
| POST | `/api/campaigns` | `{"name": "Nouvelle campagne", "description": "Test"}` | 201 |
| GET | `/api/campaigns/1` | — | 200 |
| PUT | `/api/campaigns/1` | `{"name": "La Crypte d'Ébène", "description": "Modifiée"}` | 200 |
| DELETE | `/api/campaigns/{id}` | — | 200 |

## Personnages

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| GET | `/api/campaigns/1/character-games` | — | 200 |
| POST | `/api/campaigns/1/character-games` | `{"name": "Nyx", "description": "Voleuse", "notes": "", "sheet": {"level": 1, "hp": 10, "strength": 10, "dexterity": 14, "intelligence": 12, "charisma": 11}}` | 201 |
| GET | `/api/character-games/{id}` | — | 200 |
| PUT | `/api/character-games/{id}` | même corps que le POST | 200 |
| DELETE | `/api/character-games/{id}` | — | 200 |

## Sessions

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| GET | `/api/campaigns/1/sessions` | — | 200 |
| POST | `/api/campaigns/1/sessions` | `{"date": "2026-12-19", "description": "Dans les profondeurs"}` | 201 |
| GET | `/api/sessions/{id}` | — | 200 |
| PUT | `/api/sessions/{id}` | `{"date": "2026-12-20", "description": "Reportée"}` | 200 |
| DELETE | `/api/sessions/{id}` | — | 200 |

## Événements

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| GET | `/api/campaigns/1/event-games` | — | 200 |
| GET | `/api/campaigns/1/event-games?search=portes` | — | 200 |
| POST | `/api/campaigns/1/event-games?sessionId=1` (`sessionId` facultatif) | `{"name": "Embuscade", "description": "Des goules attaquent."}` | 201 |
| GET | `/api/event-games/{id}` | — | 200 |
| PUT | `/api/event-games/{id}?sessionId=1` | `{"name": "Embuscade", "description": "En pleine nuit."}` | 200 |
| DELETE | `/api/event-games/{id}` | — | 200 |

`{id}` = l'id renvoyé par le POST correspondant.

## Cas d'erreur

| Test | Code attendu |
|---|---|
| `GET /api/campaigns/1` sans être connecté | 401 |
| `POST /api/auth/login` avec un mauvais mot de passe | 401 |
| `PUT /api/campaigns/1` connecté avec `lyra` (pas Game Master) | 403 |
| `GET /api/campaigns/999` | 404 |
| `POST /api/campaigns/1/event-games?sessionId=X` avec une session d'une autre campagne | 400 |
