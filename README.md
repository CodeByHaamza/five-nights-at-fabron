<div align="center">

<img src="assets/banner.svg" alt="Five Nights at Fabron — Jeu de survie client-serveur Spring Boot et JS" width="100%">

<br><br>

<a href="https://univ-cotedazur.fr" target="_blank">
  <img src="./frontend/assets/logo-UCA.webp" alt="Université Côte d'Azur" height="48">
</a>
&nbsp;&nbsp;&nbsp;&nbsp;
<a href="https://iut.univ-cotedazur.fr" target="_blank">
  <img src="./frontend/assets/IUT.webp" alt="IUT Nice Côte d'Azur" height="48">
</a>

<br>

<sub><i>Projet d'année de <b>BUT 2 Informatique</b> (Architecture Logicielle Client–Serveur) — IUT Nice Côte d'Azur · Université Côte d'Azur</i></sub>

<br><br>

<a href="https://github.com/CodeByHaamza/five-nights-at-fabron/actions/workflows/ci.yml">
  <img src="https://img.shields.io/github/actions/workflow/status/CodeByHaamza/five-nights-at-fabron/ci.yml?branch=main&style=for-the-badge&label=CI%20%2B%20JUnit%205&labelColor=0f172a&color=22c55e" alt="CI">
</a>
<img src="https://img.shields.io/badge/Java-17-f97316?style=for-the-badge&labelColor=0f172a&logo=openjdk&logoColor=white" alt="Java 17">
<img src="https://img.shields.io/badge/Spring%20Boot-3.2.4-22c55e?style=for-the-badge&labelColor=0f172a&logo=springboot&logoColor=white" alt="Spring Boot">
<img src="https://img.shields.io/badge/JWT-HMAC256-a78bfa?style=for-the-badge&labelColor=0f172a" alt="JWT">
<img src="https://img.shields.io/badge/Docker-Compose-0ea5e9?style=for-the-badge&labelColor=0f172a&logo=docker&logoColor=white" alt="Docker">
<img src="https://img.shields.io/badge/Licence-MIT-38bdf8?style=for-the-badge&labelColor=0f172a" alt="MIT">

<br><br>

<table>
  <tr>
    <td align="center"><b>4</b><br><sub>animatroniques IA</sub></td>
    <td align="center"><b>11</b><br><sub>caméras de campus</sub></td>
    <td align="center"><b>7</b><br><sub>suites JUnit 5</sub></td>
    <td align="center"><b>JWT + BCrypt</b><br><sub>stateless auth</sub></td>
    <td align="center"><b>Server-Auth</b><br><sub>anti-triche RAM</sub></td>
  </tr>
</table>

</div>

---

## Aperçus du jeu & Télémétrie animée

<div align="center">
  <img src="assets/gameplay-preview.svg" alt="Simulation animée du réseau de caméras et du moteur Spring Boot" width="100%">
</div>

<details open>
<summary>Captures d'écran du jeu & Diagrammes d'architecture</summary>
<br>

<div align="center">

| Écran titre | Bureau de garde |
|---|---|
| <img src="./frontend/assets/title.jpg" alt="Écran titre Five Nights at Fabron" width="420"> | <img src="./frontend/img/office/desk/desk_open.png" alt="Bureau de sécurité" width="420"> |

| Caméra Serveurs (`INT_01`) | Couverture Campus |
|---|---|
| <img src="./frontend/img/cameras/int_01/cam_int_01_golden_fabron.webp" alt="Caméra INT_01" width="420"> | <img src="./frontend/assets/cover.jpg" alt="Couverture Five Nights at Fabron" width="420"> |

| Architecture Globale (UML) | Diagramme de classes |
|---|---|
| <img src="./docs/UML/Diagramme_Architecture_Globale.png" alt="Architecture globale" width="420"> | <img src="./docs/UML/Diagramme_de_classe.png" alt="Diagramme de classes" width="420"> |

</div>

</details>

---

## Message de la Direction *(Lore)*

> *"Bienvenue sur le campus de Fabron pour votre nouveau poste d'agent de sécurité de nuit. Votre mission : surveiller la salle des serveurs jusqu'à 6h du matin via 11 caméras, deux portes blindées et une fenêtre.*
> *Attention : la climatisation est en panne. Caméras et portes font grimper la température ; à 100 %, le disjoncteur saute. Et certaines mascottes — **Bluebear**, **Redbear**, **Burncap** et **Oneeyed** — arpentent les couloirs."*

---

## Architecture Technique

- **Backend (`backend/`)** : Java 17, Spring Boot 3.2.4, Spring Security Stateless + **JWT** (`@Value("${jwt.secret}")`), BCrypt, JPA/Hibernate (`MariaDB 11` en prod / `H2` en tests), moteur thread-safe (`ConcurrentHashMap` + ticks serveur).
- **Frontend (`frontend/`)** : HTML5, CSS3 (effets CRT, scanlines, vignettage), Vanilla JS ES6 (Fetch API, gestion audio complète & jumpscares).
- **Documentation & Livrables (`docs/`)** : cahier des charges, rapport complet (`Rapport — Five Nights at Fabron.pdf`) et diagrammes UML.

---

## Démarrage rapide

### Avec Docker Compose (recommandé)

```bash
cp .env.example .env
make up        # ou : docker compose up --build -d
```

- **Jeu (Frontend)** : http://localhost:3000
- **API Backend** : http://localhost:8080 (`/api/health`)

### Tests automatisés JUnit 5 (H2 in-memory, sans BDD externe)

```bash
make test      # ou : cd backend && ./mvnw test
```

---

## Contexte académique & Équipe (BUT 2 Informatique)

Ce projet a été développé dans le cadre de ma **2ᵉ année de BUT Informatique** à l'**IUT Nice Côte d'Azur** (*Architecture Logicielle Client–Serveur*) :

<div align="center">

<table>
  <thead>
    <tr>
      <th align="center" width="170">Développeur</th>
      <th align="left">Rôle &amp; Contributions</th>
      <th align="center" width="140">Mascotte</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><b>Hamza KARROUCHI</b></td>
      <td>Logique fonctionnelle, équilibrage, sound design, Docker &amp; Clean Code</td>
      <td align="center"><img src="./frontend/assets/oneeyed.png" width="90" alt="Oneeyed"/><br/><sub><b>Oneeyed</b></sub></td>
    </tr>
    <tr>
      <td align="center"><b>Nathan LASSAUNIÈRE</b></td>
      <td>Architecture backend, Spring Boot, API REST, JWT &amp; moteur serveur</td>
      <td align="center"><img src="./frontend/assets/burncap.png" width="90" alt="Burncap"/><br/><sub><b>Burncap</b></sub></td>
    </tr>
    <tr>
      <td align="center"><b>Damien LE DAIN</b></td>
      <td>Frontend UI/UX, animations CRT, base MySQL &amp; gestion Git initiale</td>
      <td align="center"><img src="./frontend/assets/redbear.png" width="90" alt="Redbear"/><br/><sub><b>Redbear</b></sub></td>
    </tr>
  </tbody>
</table>

</div>

> Projet étudiant non-commercial réalisé à des fins pédagogiques, inspiré de *Five Nights at Freddy's*.
