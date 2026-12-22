<div align="center">

<img src="assets/banner.svg" alt="Five Nights at Fabron — Dossier d'Incident Nocturne (BUT 2)" width="100%">

<br><br>

<code>[ ARCHIVE RESTREINTE · INCIDENT FABRON #4703 · NE PAS DIFFUSER AVANT 06H00 ]</code>

<br><br>

<a href="https://iut.univ-cotedazur.fr/" target="_blank">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/logo-iut-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/logo-iut-light.png">
    <img src="assets/logo-iut-light.png" alt="IUT Nice Côte d'Azur" height="60">
  </picture>
</a>
&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
<a href="https://univ-cotedazur.fr/" target="_blank">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/logo-uca-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="assets/logo-uca-light.png">
    <img src="assets/logo-uca-light.png" alt="Université Côte d'Azur" height="44">
  </picture>
</a>

<br>

<sub><i>Projet d'année de <b>BUT 2 Informatique</b> (Architecture Logicielle Client–Serveur) — IUT Nice Côte d'Azur · Université Côte d'Azur</i></sub>

<br><br>

<a href="https://github.com/CodeByHaamza/five-nights-at-fabron/actions/workflows/ci.yml">
  <img src="https://img.shields.io/github/actions/workflow/status/CodeByHaamza/five-nights-at-fabron/ci.yml?branch=main&style=for-the-badge&label=CI%20%2B%20JUnit%205&labelColor=090204&color=dc2626" alt="CI">
</a>
<img src="https://img.shields.io/badge/Java-17-dc2626?style=for-the-badge&labelColor=090204&logo=openjdk&logoColor=white" alt="Java 17">
<img src="https://img.shields.io/badge/Spring%20Boot-3.5-991b1b?style=for-the-badge&labelColor=090204&logo=springboot&logoColor=white" alt="Spring Boot">
<img src="https://img.shields.io/badge/JWT-HMAC256-7f1d1d?style=for-the-badge&labelColor=090204" alt="JWT">
<img src="https://img.shields.io/badge/Docker-Compose-1e293b?style=for-the-badge&labelColor=090204&logo=docker&logoColor=white" alt="Docker">
<img src="https://img.shields.io/badge/Server--Auth-RAM%20Anti--Triche-b91c1c?style=for-the-badge&labelColor=090204" alt="Server-Authoritative">

</div>

---

## `// TRANSCRIPTION AUDIO #01 — BÂTIMENT FABRON (00:00 AM)`

> *« Bonjour… euh… bienvenue sur le campus de Fabron pour votre premier poste de garde de nuit. Si vous écoutez cette bande, la grille d'entrée vient de se verrouiller derrière vous jusqu'à **06h00 du matin**.*
>
> *Votre rôle paraît simple : surveiller la salle des serveurs via **11 caméras de surveillance**, deux portes blindées et la fenêtre extérieure. Ah, un détail que l'administration a oublié de mentionner dans le contrat… **la climatisation est hors service**.*
>
> *Chaque porte fermée, chaque caméra allumée fait grimper la chaleur du local. À **100 %**, le disjoncteur saute. Et dans le noir complet… **ne vous retournez pas**. Certains anciens… occupants du bâtiment — **Oneeyed**, **Burncap**, **Redbear**, **Bluebear** — errent dès minuit dans les couloirs.*
>
> *Et si un écran affiche une salle vide alors que vous entendez respirer derrière vous… **fermez les yeux. C'est déjà trop tard.** »*

---

## `// MONITEUR DE SURVEILLANCE CORROMPU (EN DIRECT)`

<div align="center">
  <img src="assets/gameplay-preview.svg" alt="Simulation corrompue du réseau de caméras Five Nights at Fabron" width="100%">
</div>

### Preuves visuelles extraites des serveurs (02h49 – 04h17)

<div align="center">

| `02:49 AM` — Coupure générale · *Oneeyed à la porte* | `03:11 AM` — `CAM EXT-01` · *Quelqu'un grimpe la façade* |
|:---:|:---:|
| <img src="./frontend/img/office/desk/desk_blackout_oneeyed.webp" alt="Blackout salle TP avec Oneeyed" width="420"> | <img src="./frontend/img/cameras/ext_01/cam_ext_01_burncap_03.webp" alt="Burncap grimpant vers la fenêtre CAM EXT-01" width="420"> |
| **`03:44 AM` — Salle TP · *Encerclé sur les deux flancs*** | **`04:17 AM` — `CAM INT-01` · *Anomalie dans les serveurs*** |
| <img src="./frontend/img/office/desk/desk_open_redbear_left_bluebear_right.webp" alt="Redbear à gauche et Bluebear à droite" width="420"> | <img src="./frontend/img/cameras/int_01/cam_int_01_golden_fabron.webp" alt="GoldenFabron dans la salle des serveurs" width="420"> |

</div>

<details>
<summary><b>⚠️ [ALERTE COGNITIVE] Ouvrir les captures de jumpscares (déconseillé dans le noir)</b></summary>
<br>

<div align="center">

| `G̸o̷l̵d̴e̷n̸F̵a̷b̸r̵o̵n̸` *(ERREUR)* | `Oneeyed` | `Burncap` |
|:---:|:---:|:---:|
| <img src="./frontend/img/jumpscares/jumpscare_goldenfabron.png" width="250" alt="Jumpscare GoldenFabron"> | <img src="./frontend/img/jumpscares/jumpscare_oneeyed.png" width="250" alt="Jumpscare Oneeyed"> | <img src="./frontend/img/jumpscares/jumpscare_burncap.png" width="250" alt="Jumpscare Burncap"> |

| `Redbear` | `Bluebear` |
|:---:|:---:|
| <img src="./frontend/img/jumpscares/jumpscare_redbear.png" width="250" alt="Jumpscare Redbear"> | <img src="./frontend/img/jumpscares/jumpscare_bluebear.png" width="250" alt="Jumpscare Bluebear"> |

</div>

</details>

---

## `// BESTIAIRE — DOSSIERS DES ENTITÉS RECENSÉES`

<div align="center">

<table>
  <thead>
    <tr>
      <th align="center" width="130">Entité</th>
      <th align="left">Comportement &amp; Protocole d'attaque</th>
      <th align="center" width="150">Vecteur d'intrusion</th>
      <th align="center" width="150">Sujet d'origine</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><img src="./frontend/assets/oneeyed.png" width="84" alt="Oneeyed"><br><b>Oneeyed</b></td>
      <td>Se terre dans l'obscurité de la salle serveur et profite de la moindre <b>coupure électrique</b> ou porte oubliée pour surgir dans l'encadrement.</td>
      <td align="center"><code>Porte Gauche</code><br><code>Blackout</code></td>
      <td align="center"><b>Hamza KARROUCHI</b></td>
    </tr>
    <tr>
      <td align="center"><img src="./frontend/assets/burncap.png" width="84" alt="Burncap"><br><b>Burncap</b></td>
      <td>Rôde dans la cour extérieure puis <b>escalade silencieusement la façade</b> pour vous observer depuis la fenêtre vitrée.</td>
      <td align="center"><code>EXT_01 → Fenêtre</code></td>
      <td align="center"><b>Nathan LASSAUNIÈRE</b></td>
    </tr>
    <tr>
      <td align="center"><img src="./frontend/assets/redbear.png" width="84" alt="Redbear"><br><b>Redbear</b></td>
      <td>Approche méthodique par l'aile gauche. Si vous l'entendez gratter derrière le mur, verrouillez immédiatement l'issue.</td>
      <td align="center"><code>Couloir Gauche</code></td>
      <td align="center"><b>Damien LE DAIN</b></td>
    </tr>
    <tr>
      <td align="center"><img src="./frontend/assets/bluebear.png" width="84" alt="Bluebear"><br><b>Bluebear</b></td>
      <td>Contourne votre angle mort par l'aile droite et coordonne souvent ses attaques avec Redbear pour saturer votre thermomètre.</td>
      <td align="center"><code>Couloir Droit</code></td>
      <td align="center"><b>Damien NOUVELLON</b></td>
    </tr>
    <tr>
      <td align="center"><img src="./frontend/assets/goldenfabron.png" width="84" alt="GoldenFabron"><br><b>G̸̡͓̻͊̑̕o̷̧͚͔͑̀͝l̵̡̛͉̰̑̿d̴̨͙͓͐̀̕ȇ̷̢͚͙̓͝n̸̡̛͓͔̒̿F̵̨̧͙̓̀͝a̷̡͚͓͊̑͠b̸̨̛͙̻̕͝r̷̡͓͔͑̀͠o̵̧͚͙͊̓͝n̸̡̛͓̻̒͝</b></td>
      <td><code>[ERREUR : fichier corrompu]</code> — Apparaît aléatoirement sur la caméra <code>INT_01</code> ou directement dans votre bureau sans itinéraire connu.</td>
      <td align="center"><code>SIGNAL INCONNU</code></td>
      <td align="center"><b>S̵T̵A̵C̵Y̵ ̵D̵Ö̵D̵Ę̵</b></td>
    </tr>
  </tbody>
</table>

</div>

---

## `// ARCHITECTURE SERVER-AUTHORITATIVE (SPRING BOOT + JWT)`

Le serveur simule chaque nuit **seconde par seconde** : monstres, température, porte des serveurs et heure. Le navigateur envoie des gestes et affiche le résultat.

- **Se taire ne sauve pas** : à la requête suivante, le serveur rejoue tout le temps écoulé.
- **Recharger la page non plus** : la nuit en cours reprend là où elle en est.
- **Une nuit compte une seule fois**, même si deux requêtes arrivent ensemble.

Règles détaillées et rôle de chaque classe : [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

```text
  [Client Vanilla JS]  ─── Fetch + Bearer JWT ──▶  [Spring Security Stateless]
     · Effets CRT / Scanlines                         · JwtUtil (@Value jwt.secret)
     · Sons & Jumpscares                              · GameEngineService (une nuit = 360 s simulées)
     · Polling /api/game/state                        · MariaDB 11 (Prod) / H2 (Tests)
```

<details>
<summary><b>Architecture UML &amp; Checklist Cahier des Charges (BUT 2)</b></summary>
<br>

<div align="center">

| Architecture Globale | Diagramme de classes |
|---|---|
| <img src="./docs/UML/Diagramme_Architecture_Globale.png" alt="Architecture globale" width="420"> | <img src="./docs/UML/Diagramme_de_classe.png" alt="Diagramme de classes" width="420"> |

</div>

- **Backend (`backend/`)** : Java 17, Spring Boot 3.5, API REST JSON (`/api/auth/*`, `/api/game/*`, `/api/leaderboard`, `/api/health`), BCrypt + JWT HMAC256, JPA/Hibernate.
- **Frontend (`frontend/`)** : modules ES sans dépendance ni compilation, servis par nginx sur la même adresse que l'API.
- **Tests (`make test`)** : 10 suites JUnit 5 sur base H2 en mémoire (moteur de nuit, API, droits, enregistrement) et 4 tests Node qui vérifient que chaque situation a son image et ses sons. La CI installe aussi le jeu complet avec Docker.
- **Livrables (`docs/`)** : cahier des charges officiel (`Mini-projet___Jeu_Vidéo_Web_Client_serveur.pdf`), rapport complet (`Rapport — Five Nights at Fabron.pdf`) et schémas UML.

</details>

---

## `// PRENDRE VOTRE QUART DE NUIT`

```bash
cp .env.example .env
make up        # http://localhost:3000 (API sur :8080, MariaDB sur :3307)
make test      # Tests du serveur (H2 en mémoire) et du navigateur (Node 20+)
```

Trois comptes de démonstration remplissent le classement : `Gardien de nuit`, `Veilleuse` et `Stagiaire`, mot de passe `demo1234`.

| Touche | Action |
|:---:|---|
| <kbd>Q</kbd> <kbd>D</kbd> | Porte gauche, porte droite |
| <kbd>Espace</kbd> | Caméras ; à la fenêtre, l'ouvrir ou la fermer |
| <kbd>←</kbd> <kbd>→</kbd> | Changer de caméra |
| <kbd>F</kbd> | Aller à la fenêtre et en revenir |
| <kbd>E</kbd> | Rouvrir la porte des serveurs |

Pour les outils de développement (choisir sa nuit, déplacer un monstre), inscrivez un compte puis ajoutez son pseudo à `DEV_PLAYERS` dans `.env`.

---

## `// SURVIVANTS — ÉQUIPE BUT 2 & TESTEURS`

- **Hamza KARROUCHI** — Logique fonctionnelle, équilibrage des ressources, sound design, Docker & Clean Code *(Oneeyed)*
- **Nathan LASSAUNIÈRE** — Architecture globale, backend Spring Boot, API REST, JWT & moteur IA serveur *(Burncap)*
- **Damien LE DAIN** — Frontend CRT/vignettage, animations/jumpscares, base MySQL & dépôt initial *(Redbear)*

Un grand merci à **Damien NOUVELLON** (*Bluebear*), **Stacy DODĘ** (*GoldenFabron*) et aux testeurs de l'**IUT Nice Côte d'Azur** qui ont survécu — ou non — à leurs quarts de nuit.

> *Projet étudiant non-commercial réalisé dans un cadre pédagogique (BUT 2 Informatique), librement inspiré de Five Nights at Freddy's.*
