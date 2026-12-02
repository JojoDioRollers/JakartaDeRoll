# JakartaDeRoll — Backend

Application Spring Boot d'aide aux jeux de rôle : un **Game Master** crée une campagne, y ajoute des joueurs,
planifie des sessions et crée des événements ; les **joueurs** créent leurs personnages (avec une fiche de
caractéristiques), consultent l'historique et lancent des dés.

Tout le front-end est fait en **Thymeleaf + Tailwind CSS** (pas de framework JavaScript). Une petite **API REST** `/api`
(JSON) offre en plus un CRUD.

## Lancer le projet

Prérequis : **Java 17** ou plus. Maven n'est pas nécessaire (le wrapper `mvnw` le télécharge).

```bash
cd backend
./mvnw spring-boot:run          # Git Bash, Linux, macOS
mvnw.cmd spring-boot:run        # cmd ou PowerShell sous Windows
```

Puis ouvrir **http://localhost:8080** et se connecter avec un compte de démo.

> **Dépannage :** si Maven échoue avec `PKIX path building failed`, c'est souvent un antivirus (Avast, Kaspersky…)
> qui inspecte le HTTPS. Sous Windows : `export MAVEN_OPTS="-Djavax.net.ssl.trustStoreType=Windows-ROOT"` (Git Bash), puis relancer.

## Base de données H2 (dans le dépôt)

La base est un fichier H2 **versionné** : `backend/data/jakartaderoll.mv.db`, déjà rempli avec les données de démo.

- Console : **http://localhost:8080/h2-console** — JDBC URL `jdbc:h2:file:./data/jakartaderoll`, utilisateur `sa`, mot de passe vide.
- Si le fichier est absent, `DataInitializer` recrée les données de démo au démarrage.
- L'application écrit dans ce fichier à chaque lancement. **Avant de commiter**, si vous ne voulez pas envoyer vos
  données de test : `git restore backend/data` (application arrêtée). Ne le modifiez dans un commit que volontairement,
  sinon chacun aura des conflits.

## Comptes de démo

Mot de passe pour tous : **`1234`**

| Pseudo | Rôle dans « La Crypte d'Ébène » | Personnage |
|---|---|---|
| `sorcero` | Game Master | Le Gardien (PNJ) |
| `lyra` | Joueuse | Elwyn, elfe magicienne |
| `thorin` | Joueur | Brok, nain guerrier |

La campagne contient aussi une session (05/12/2026, « Arrivée à la crypte ») et deux événements.

---

## Conformité au sujet

| Exigence / critère | Où c'est fait |
|---|---|
| Spring Boot + Spring Data JPA + Spring MVC + Thymeleaf | `pom.xml`, `repository/`, `controller/web/`, `templates/` |
| BDD H2 embarquée et présente dans le dépôt | `backend/data/jakartaderoll.mv.db` (fichier H2) |
| Au moins 5 entités | 6 : `Player`, `Campaign`, `Session`, `EventGame`, `CharacterGame`, `CharacterSheet` |
| Relation **1-1** (`@OneToOne`) | `CharacterGame` → `CharacterSheet` (fiche créée et supprimée avec le personnage) |
| Relation **1-N** (`@ManyToOne`) | `Session`, `EventGame`, `CharacterGame` → `Campaign` ; `EventGame` → `Session` ; `CharacterGame` → `Player` ; `Campaign` → `Player` (GM) |
| Relation **N-N** (`@ManyToMany`) | `Campaign` ↔ `Player` (`campaign_players`), `Session` ↔ `Player` (`session_players`), `EventGame` ↔ `CharacterGame` (`event_game_character_games`) |
| Associer / dissocier **graphiquement** (1-N et N-N) | Page campagne : ajouter/retirer un joueur, noter présent/absent. Historique : associer/retirer un personnage d'un événement. Formulaire d'événement : choisir/retirer la session (1-N) |
| Insérer, modifier, supprimer | Formulaires pour campagnes, personnages (+ fiche), sessions, événements |
| Chercher | Recherche de joueurs par pseudo (page campagne, GM), recherche d'événements par nom (historique) |
| Logique métier (pas seulement des formulaires) | Règles R1 à R11 dans `service/` + test de caractéristique (d20 + modificateur) — voir plus bas |
| Endpoint REST CRUD | `/api/...` : CRUD des campagnes, personnages, sessions, événements (tableau plus bas), liste à tester dans [ENDPOINTS.md](ENDPOINTS.md) |
| MVC pour chaque fonctionnalité, vues alimentées par leur contrôleur | Chaque page a son contrôleur dans `controller/web/` qui remplit le `Model` ; les vues n'affichent que ce modèle |
| Application jolie / framework CSS | Tailwind CSS |

## Logique métier (dans `service/`)

| # | Règle |
|---|---|
| R1 | Pseudo et email uniques à l'inscription ; mots de passe hachés (BCrypt). |
| R2 | Le créateur d'une campagne en est le Game Master (il n'est pas dans la liste des joueurs). |
| R3 | Seul le GM modifie sa campagne, ses joueurs, ses sessions et ses événements (sinon 403). |
| R4 | Il faut être membre ou GM pour voir une campagne ou y créer un personnage (sinon 403). |
| R5 | Seul le propriétaire d'un personnage le modifie ou le supprime. |
| R6 | Un personnage créé par le GM est automatiquement un **PNJ**. |
| R7 | La fiche est créée et supprimée avec le personnage (cascade). |
| R8 | Seuls les membres peuvent être notés présents à une session ; le GM est présent d'office. |
| R9 | La session et les personnages d'un événement doivent appartenir à la même campagne. |
| R10 | Supprimer une campagne supprime ses événements, personnages, sessions, puis la campagne. |
| R11 | L'historique est trié du plus récent au plus ancien (date de création automatique). |
| Dés | Test de caractéristique : d20 + modificateur ((valeur − 10) ÷ 2) contre une difficulté ; 20 naturel = réussite, 1 naturel = échec. |

## Pages (Thymeleaf)

| URL | Page | Accès |
|---|---|---|
| `/` | Accueil | tout le monde |
| `/register`, `/login`, `POST /logout` | Inscription, connexion, déconnexion | tout le monde |
| `/dashboard` (+ `POST /campaigns`) | Mes campagnes + création d'une campagne | connecté |
| `/campaigns/{id}` (`?search=` pour le GM) | Campagne : joueurs, sessions, personnages, recherche de joueurs | membre / GM |
| `/campaigns/{id}/edit`, `POST …/delete` | Modifier / supprimer la campagne | GM |
| `POST /campaigns/{id}/players`, `POST …/players/{pid}/remove` | Associer / dissocier un joueur | GM |
| `/campaigns/{id}/character-games/new`, `…/{cid}/edit`, `POST …/{cid}/delete` | Créer / modifier / supprimer un personnage | membre / propriétaire |
| `/campaigns/{id}/sessions/new`, `…/{sid}/edit`, `POST …/{sid}/delete` | Créer / modifier / supprimer une session | GM |
| `POST /campaigns/{id}/sessions/{sid}/players/{pid}` (et `/remove`) | Noter un joueur présent / absent | GM |
| `/campaigns/{id}/history` (`?search=`) | Historique avec recherche | membre / GM |
| `/campaigns/{id}/event-games/new`, `…/{eid}/edit`, `POST …/{eid}/delete` | Créer / modifier / supprimer un événement | GM |
| `POST /campaigns/{id}/event-games/{eid}/character-games` (et `…/{cid}/remove`) | Associer / dissocier un personnage | GM |
| `/campaigns/{id}/dice` | Lancer de dés et test de caractéristique | membre / GM |

## API REST — `/api` (JSON)

Un CRUD par ressource. Toutes les routes demandent d'être connecté (cookie de session), sauf `/api/auth/login`.
Sans session : **401**. Action non autorisée : **403**. Introuvable : **404**.
Session d'une autre campagne donnée à un événement : **400**.

| Méthode | URL | Qui | Réponse |
|---|---|---|---|
| POST | `/api/auth/login` (corps `{"username","password"}`) | tout le monde | `Player` + cookie |
| POST | `/api/auth/logout` | connecté | — |
| GET | `/api/campaigns` | connecté | mes campagnes |
| POST | `/api/campaigns` | connecté (devient GM) | `Campaign` (201) |
| GET | `/api/campaigns/{id}` | membre / GM | `Campaign` |
| PUT | `/api/campaigns/{id}` | GM | `Campaign` |
| DELETE | `/api/campaigns/{id}` | GM | — |
| GET | `/api/campaigns/{id}/character-games` | membre / GM | `List<CharacterGame>` |
| POST | `/api/campaigns/{id}/character-games` | membre / GM | `CharacterGame` (201) |
| GET | `/api/character-games/{id}` | membre / GM | `CharacterGame` |
| PUT | `/api/character-games/{id}` | propriétaire | `CharacterGame` |
| DELETE | `/api/character-games/{id}` | propriétaire | — |
| GET | `/api/campaigns/{id}/sessions` | membre / GM | `List<Session>` (par date) |
| POST | `/api/campaigns/{id}/sessions` | GM | `Session` (201) |
| GET | `/api/sessions/{id}` | membre / GM | `Session` |
| PUT | `/api/sessions/{id}` | GM | `Session` |
| DELETE | `/api/sessions/{id}` | GM | — |
| GET | `/api/campaigns/{id}/event-games?search=…` | membre / GM | `List<EventGame>` (plus récent d'abord) |
| POST | `/api/campaigns/{id}/event-games?sessionId=…` | GM | `EventGame` (201) |
| GET | `/api/event-games/{id}` | membre / GM | `EventGame` |
| PUT | `/api/event-games/{id}?sessionId=…` | GM | `EventGame` |
| DELETE | `/api/event-games/{id}` | GM | — |

Les associations (joueurs, présences, personnages d'un événement), l'inscription et les dés se font sur les pages.

La liste des endpoints à tester, avec des exemples de corps JSON et les codes attendus : [ENDPOINTS.md](ENDPOINTS.md).

## Organisation du code

```
com.jakartaderoll
├── config/          LoginInterceptor (connexion obligatoire), WebConfig, DataInitializer
├── entity/          Player, Campaign, Session, EventGame, CharacterGame, CharacterSheet
├── repository/      un JpaRepository par entité (sauf CharacterSheet, gérée en cascade)
├── service/         la logique métier (R1 à R11, dés), partagée par les pages et l'API
└── controller/
    ├── web/         @Controller : remplissent le Model et renvoient un template Thymeleaf
    └── api/         @RestController : renvoient du JSON (/api)
```

## Pour comprendre le code

- [docs/EXPLICATIONS.md](../docs/EXPLICATIONS.md) : la logique du code, couche par couche.
- [docs/PROMPT_DIAGRAMMES.md](../docs/PROMPT_DIAGRAMMES.md) : le prompt pour refaire les diagrammes de classes.
