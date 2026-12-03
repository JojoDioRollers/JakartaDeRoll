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
| GET | `/api/characters/campaign/1` | — | 200 |
| POST | `/api/characters/campaign/1` | `{"name": "Nyx", "description": "Voleuse", "notes": "", "sheet": {"level": 1, "base_stats": [50,50,50,50,50,50,50,50,50,50], "base_res": [0,0,0,0,0], "base_hits": 20, "hits_current": 25, "endurance": 0, "recovery": 1, "size": 0, "stride": 0, "height": 70, "weight": 185, "training": {"Perception": 1, "Body_Development": 1}}}` | 201 |
| GET | `/api/characters/{id}` | — | 200 |
| PUT | `/api/characters/{id}` | même corps que le POST | 200 |
| DELETE | `/api/characters/{id}` | — | 204 |

`base_stats` suit l'ordre de l'enum `Stat` (10 valeurs), `base_res` celui de `Res` (5 valeurs), sinon 400.

## Sessions

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| GET | `/api/sessions/campaign/1` | — | 200 |
| POST | `/api/sessions/campaign/1` | `{"date": "2026-12-19", "description": "Dans les profondeurs"}` | 201 |
| GET | `/api/sessions/{id}` | — | 200 |
| PUT | `/api/sessions/{id}` | `{"date": "2026-12-20", "description": "Reportée"}` | 200 |
| DELETE | `/api/sessions/{id}` | — | 204 |
| POST | `/api/sessions/{id}/players/{memberId}` | — | 200 |
| DELETE | `/api/sessions/{id}/players/{memberId}` | — | 204 |

## Événements

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| GET | `/api/events/campaign/1` | — | 200 |
| GET | `/api/events/campaign/1/search?text=portes` | — | 200 |
| POST | `/api/events/campaign/1?sessionId=1` (`sessionId` facultatif, plusieurs possibles : `?sessionId=1&sessionId=2`) | `{"name": "Embuscade", "description": "Des goules attaquent."}` | 201 |
| GET | `/api/events/{id}` | — | 200 |
| PUT | `/api/events/{id}?sessionId=1` | `{"name": "Embuscade", "description": "En pleine nuit."}` | 200 |
| DELETE | `/api/events/{id}` | — | 204 |
| POST | `/api/events/{id}/characters/{characterId}` | — | 204 |
| DELETE | `/api/events/{id}/characters/{characterId}` | — | 204 |

## Dés

| Méthode | URL | Corps JSON | Code attendu |
|---|---|---|---|
| POST | `/api/dice/roll?count=2&faces=20` | — | 200 |
| POST | `/api/dice/check?characterGameId=1&ability=Perception&difficulty=100` | — | 200 |

`ability` : une compétence de `Skills`, une résistance de `Res`, `ENDURANCE` ou `INITIATIVE`.

`{id}` = l'id renvoyé par le POST correspondant.

## Cas d'erreur

| Test | Code attendu |
|---|---|
| `GET /api/campaigns/1` sans être connecté | 401 |
| `POST /api/auth/login` avec un mauvais mot de passe | 401 |
| `PUT /api/campaigns/1` connecté avec `lyra` (pas Game Master) | 403 |
| `GET /api/campaigns/999` | 404 |
| `POST /api/events/campaign/1?sessionId=X` avec une session d'une autre campagne | 400 |
