<div align="center">

<img src="assets/banner.svg" alt="Five Nights at Fabron : les cinq monstres dans la pénombre, puis seulement leurs yeux" width="100%">

<br><br>

<a href="https://iut.univ-cotedazur.fr/"><picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/logo-iut-dark.png">
  <img src="assets/logo-iut-light.png" alt="IUT Nice Côte d'Azur" height="56">
</picture></a>
&nbsp;&nbsp;&nbsp;&nbsp;
<a href="https://univ-cotedazur.fr/"><picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/logo-uca-dark.png">
  <img src="assets/logo-uca-light.png" alt="Université Côte d'Azur" height="42">
</picture></a>

<br>

<sub>Projet client-serveur, <b>BUT 2 Informatique</b>, IUT Nice Côte d'Azur</sub>

<br><br>

<a href="https://github.com/CodeByHaamza/five-nights-at-fabron/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/CodeByHaamza/five-nights-at-fabron/ci.yml?branch=main&style=for-the-badge&labelColor=12061a&label=CI&color=4cc26b" alt="État de la CI"></a>
<img src="https://img.shields.io/badge/Java_17-serveur-ff4a4a?style=for-the-badge&labelColor=12061a&logo=openjdk&logoColor=white" alt="Serveur en Java 17">
<img src="https://img.shields.io/badge/Spring_Boot_3.5-API-b45cff?style=for-the-badge&labelColor=12061a&logo=springboot&logoColor=white" alt="API Spring Boot 3.5">
<img src="https://img.shields.io/badge/JavaScript-sans_bibliothèque-ffc74f?style=for-the-badge&labelColor=12061a&logo=javascript&logoColor=white" alt="JavaScript sans bibliothèque">
<img src="https://img.shields.io/badge/MariaDB_11-données-62b4ff?style=for-the-badge&labelColor=12061a&logo=mariadb&logoColor=white" alt="MariaDB 11">

<br><br>

**[Jouer](#jouer)** · **[La nuit](#la-nuit)** · **[Les monstres](#les-monstres)** · **[Sous le capot](#sous-le-capot)** · **[Tests](#tests)** · **[L'équipe](#léquipe)**

</div>

> *« Bonjour… euh… bienvenue à Fabron pour votre premier poste de gardien de nuit. La grille vient de se verrouiller
> derrière vous. Ah, un détail oublié dans le contrat : la climatisation est en panne. »*

Vous gardez la salle des serveurs de l'IUT de minuit à 6 h, avec onze caméras, deux portes et une fenêtre. Tout fermer
vous protège, mais fait monter la température. À 100 %, le courant saute.

<div align="center">
<img src="assets/captures/partie.webp" alt="Une partie : Bluebear passe de caméra en caméra, apparaît à la porte droite, et la porte se ferme juste à temps" width="820">
</div>

## Jouer

Il faut [Docker](https://docs.docker.com/get-docker/) et `make`.

```bash
git clone https://github.com/CodeByHaamza/five-nights-at-fabron.git && cd five-nights-at-fabron
cp .env.example .env
make up      # puis http://localhost:3000
```

Créez un compte, ou prenez `Gardien de nuit` (mot de passe `demo1234`), déjà au classement. Mettez un casque : on entend
les monstres avant de les voir.

| Touche | Action |
|:---:|---|
| <kbd>Q</kbd> <kbd>D</kbd> | Porte gauche, porte droite |
| <kbd>Espace</kbd> | Caméras ; à la fenêtre, l'ouvrir ou la fermer |
| <kbd>←</kbd> <kbd>→</kbd> | Changer de caméra |
| <kbd>F</kbd> | Aller à la fenêtre et en revenir |
| <kbd>E</kbd> | Rouvrir la porte des serveurs, depuis la caméra INT 1 |

## La nuit

<table>
<tr>
<td width="50%"><img src="assets/captures/portes.webp" alt="Redbear à la porte gauche et Bluebear à la porte droite"></td>
<td width="50%"><img src="assets/captures/coupure.webp" alt="Le bureau dans le noir, le visage de Oneeyed dans l'encadrement"></td>
</tr>
<tr>
<td><b>Fermez, comptez trois secondes, rouvrez.</b> Le monstre repart. Une porte fermée trop longtemps chauffe la salle.</td>
<td><b>À 100 %, plus de courant.</b> Une boîte à musique, un visage qui clignote, et une seule chance : que 6 h sonnent avant.</td>
</tr>
<tr>
<td><img src="assets/captures/fenetre.webp" alt="Burncap escalade la façade, vu de la caméra EXT 1"></td>
<td><img src="assets/captures/golden.webp" alt="Golden Fabron devant la salle des serveurs"></td>
</tr>
<tr>
<td><b>Quelqu'un grimpe la façade.</b> Votre regard fige Burncap pendant sa montée. Une fois à la fenêtre, il l'énerve.</td>
<td><b>La porte des serveurs se referme seule.</b> Rouvrez-la vite. Dès la nuit 4, il arrive qu'on y voie autre chose.</td>
</tr>
</table>

Une nuit dure six minutes et chaque nuit gagnée rend la suivante plus dure. Les chiffres exacts sont dans
[les règles](docs/ARCHITECTURE.md#règles).

## Les monstres

<div align="center">
<img src="assets/plan.svg" alt="Plan animé de l'IUT : le trajet de chaque monstre jusqu'au bureau" width="820">
</div>

| | Monstre | Ce qu'il faut savoir | D'après |
|:---:|---|---|---|
| <img src="assets/captures/tete-bluebear.webp" width="72" alt=""> | **Bluebear** | Le plus rapide. Toujours le premier dehors, par la porte droite. | Damien Nouvellon |
| <img src="assets/captures/tete-redbear.webp" width="72" alt=""> | **Redbear** | Quitte le CROUS après Bluebear, contourne le bâtiment et arrive à gauche. | Damien Le Dain |
| <img src="assets/captures/tete-oneeyed.webp" width="72" alt=""> | **Oneeyed** | Porte droite, dès la nuit 3. C'est aussi lui qui vient quand le courant saute. | Hamza Karrouchi |
| <img src="assets/captures/tete-burncap.webp" width="72" alt=""> | **Burncap** | Grimpe jusqu'à la fenêtre dès la nuit 2, de plus en plus vite. | Nathan Lassaunière |
| <img src="assets/captures/tete-goldenfabron.webp" width="72" alt=""> | **Golden Fabron** | `fichier corrompu` | S̵t̵a̵c̵y̵ ̵D̵o̵d̵ę̵ |

<details>
<summary><b>Voir leurs attaques</b> (images fixes, déconseillées dans le noir)</summary>
<br>
<img src="assets/captures/attaques.webp" alt="Le visage de chaque monstre au moment de l'attaque" width="100%">
</details>

## Sous le capot

```mermaid
flowchart LR
    N["Navigateur<br/>gestes, sons, images"] -- "portes fermées,<br/>caméra regardée" --> S
    S["Serveur Spring Boot<br/>simule la nuit"] -- "monstres, température,<br/>heure" --> N
    S -- "nuits et scores" --> B[("MariaDB")]
```

- **Le serveur ne croit personne.** Il simule monstres, température et heure ; le navigateur envoie des gestes et montre le résultat.
- **Se taire ne sauve pas.** À la requête suivante, le serveur rejoue chaque seconde écoulée.
- **Recharger la page non plus.** La nuit reprend là où elle en est, portes comprises.
- **Une nuit compte une seule fois**, même si deux requêtes arrivent ensemble.

| Document | Contenu |
|---|---|
| [Architecture](docs/ARCHITECTURE.md) | rôle de chaque classe, simulation, règles chiffrées |
| [Changements](CHANGELOG.md) | ce que chaque version a corrigé |
| [Diagrammes du rendu](docs/UML) | architecture, classes, base de données, séquence |
| [Rapport](<docs/Rapport — Five Nights at Fabron.pdf>) | le dossier remis à l'IUT |

## Tests

| Quoi | Comment |
|---|---|
| Règles et API | JUnit 5, avec une horloge et des dés truqués |
| Images et sons | Node vérifie que chaque situation possible a son image |
| Installation | la CI installe le jeu avec Docker, crée un joueur et commence une nuit |

`make test` lance les deux premiers. Il faut Java 17 et Node 20.

<details>
<summary>Choisir sa nuit ou déplacer un monstre</summary>
<br>

Inscrivez un compte, ajoutez son pseudo à `DEV_PLAYERS` dans `.env`, puis relancez `make up`. Un panneau apparaît dans le menu et pendant la partie.

</details>

## L'équipe

| | Rôle |
|---|---|
| **Hamza Karrouchi** · [@CodeByHaamza](https://github.com/CodeByHaamza) | règles et équilibrage, sons, Docker |
| **Nathan Lassaunière** | architecture, serveur Spring Boot, comportement des monstres |
| **Damien Le Dain** | interface, animations, base de données |

Merci à **Damien Nouvellon** ([@Corbover](https://github.com/Corbover)) et **Stacy Dodę**, qui ont prêté leur visage, et aux
testeurs de l'IUT qui ont survécu, ou non, à leur quart.

<sub>Projet étudiant non commercial, librement inspiré de *Five Nights at Freddy's*. Code sous [licence MIT](LICENSE).
Police VT323 sous licence OFL. Les logos appartiennent à leurs établissements.</sub>
