# Architecture

Le serveur simule la nuit, le navigateur la montre. Aucune règle du jeu n'est dans le JavaScript, sauf Golden Fabron, un clin d'œil sans effet sur les autres règles.

## Vue d'ensemble

```text
navigateur ──▶ nginx (:3000) ──┬─▶ frontend/          fichiers statiques
                               └─▶ /api ─▶ backend (:8080) ─▶ MariaDB
```

Une fois par seconde, et à chaque geste, le navigateur envoie l'état des portes et la caméra regardée à `POST /api/game/state`. La réponse contient tout ce qu'il faut afficher.

## Serveur (`backend/`)

| Paquet | Classe | Rôle |
|---|---|---|
| `auth` | `AuthController`, `PlayerRegistration` | Inscription et connexion |
| | `JwtUtil`, `JwtAuthenticationFilter` | Jeton de 24 h, joueur reconnu à chaque requête |
| | `DevPlayers` | Comptes autorisés aux outils de développement |
| `game` | `GameState` | Une nuit : son horloge, ses portes, ses monstres |
| | `PowerRoom` | Température, porte des serveurs, coupure de courant |
| | `Animatronic` | Déplacement au dé, attente devant une issue, attaque |
| | `DoorAnimatronic` | Ce que partagent Bluebear, Redbear et Oneeyed |
| | `GameEngineService` | Parties en mémoire, une seule requête à la fois par joueur |
| | `NightRecorder` | Début et issue des nuits en base |
| | `GameController`, `DevController` | L'API |
| `score` | `ScoreController` | Classement public |

### Le temps

`GameState` a sa propre horloge. À chaque requête, `advanceTo` rejoue les secondes écoulées avec les portes telles qu'elles étaient, puis les nouveaux gestes s'appliquent. Une nuit dure 360 s et démarre à la première synchronisation. Une partie délaissée est jugée et libérée cinq minutes après sa fin.

L'heure vient d'un `Clock` injecté et le hasard d'un `RandomGenerator` : les tests avancent l'une et pipent l'autre.

## Règles

### Monstres

À intervalle régulier, un monstre lance un dé à 20 faces. S'il fait au plus le numéro de la nuit (10 maximum), il avance d'une pièce.

| Monstre | Dès la nuit | Intervalle | Itinéraire |
|---|:---:|:---:|---|
| Bluebear | 1 | 4 s | EXT 3 → EXT 2 → INT 5 → INT 3 → ESC 1 → porte droite |
| Redbear | 1 | 5 s | EXT 3 → EXT 2 → INT 5 → ESC 3 → ESC 2 → INT 2 → porte gauche |
| Oneeyed | 3 | 6 s | EXT 3 → EXT 2 → INT 5 → INT 4 → INT 3 → ESC 1 → porte droite |
| Burncap | 2 | 10 s − 0,4 s par nuit | EXT 1, en trois étapes, puis la fenêtre |

- Ils quittent le CROUS dans l'ordre : Bluebear, Redbear, Oneeyed.
- Entrer dans une pièce occupée pousse son occupant plus loin. S'il attend à une porte, personne ne bouge.
- Issue fermée pendant 3 s : le monstre repart.
- Porte ouverte : il attaque après 3 à 9 s.
- Regarder EXT 1 fige Burncap pendant sa montée. À la fenêtre, il attaque après 4 s s'il est observé, 10 s sinon.

### Température

| Par seconde | Effet |
|---|:---:|
| Refroidissement | −1 |
| Fenêtre fermée | +2 |
| Porte des serveurs fermée | +1,5 |
| Porte fermée | +0,75 chacune |
| Caméras allumées, une issue fermée | +0,5 |
| Caméras allumées, tout ouvert | la température ne bouge plus |

À partir de la nuit 4, l'échauffement augmente de 8 % par nuit. Toutes les 8 s, la porte des serveurs a 10 % de chances de se fermer, et 3 % de plus par nuit après la troisième. À 100 %, le courant saute : Oneeyed attaque 7 à 22 s plus tard, sauf si 6 h sonnent avant.

### Score

- Nuit gagnée : `nuit × 1000`, puis nuit suivante.
- Nuit perdue : `nuits terminées × 1000`, plus la fraction survécue sur 1000, puis retour à la nuit 1.

Seul le meilleur score est gardé.

## Navigateur (`frontend/`)

| Module | Rôle |
|---|---|
| `main.js` | Relie les autres |
| `js/night.js` | Gestes, synchronisation, coupure, victoire et défaite |
| `js/scenes.js` | Quelle image pour quelle situation (fonctions pures) |
| `js/audio.js` | Sons, téléphone, boîte à musique |
| `js/menu.js` | Connexion, classement, consignes |
| `js/dev.js` | Outils de développement |
| `js/api.js` | Requêtes et joueur connecté |

## Développer sans Docker

```bash
cd backend && ./mvnw spring-boot:run   # MariaDB attendue sur localhost:3306, voir application.properties
```

Puis ouvrir `frontend/index.html` avec Live Server (port 5500), déjà autorisé à appeler l'API.

## Pistes

- WebSocket à la place d'une requête par seconde.
- Nuits spéciales, avec leur propre liste de monstres.
