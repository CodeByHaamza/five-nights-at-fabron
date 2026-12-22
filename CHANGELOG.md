# Changelog

## [1.2.0] - 2026-12-22
### Corrigé
- Les monstres n'avançaient que lorsque le navigateur interrogeait le serveur : il suffisait de se taire six minutes pour gagner.
- **La coupure de courant ne tuait que les développeurs.** Pour les autres, le serveur refusait l'attaque de Oneeyed et la nuit continuait dans le noir.
- S'inscrire sous un certain prénom donnait accès aux outils de développement.
- Un pseudo contenant du HTML s'exécutait chez tous ceux qui ouvraient le classement.
- Après une attaque, fermer l'onglet évitait la défaite ; recharger la page offrait une nuit neuve.
- Deux requêtes simultanées à 6 h pouvaient compter deux victoires.
- Un monstre poussé hors d'une porte disparaissait dans le bureau, sans attaquer ni revenir.
- L'introduction de 20 s était décomptée de la première nuit.
- Une connexion sans mot de passe, ou une valeur inattendue, provoquait une erreur 500.

### Ajouté
- Commandes au clavier, page Consignes, bouton pour couper le son, alerte « signal perdu ».
- La nuit en cours reprend après un rechargement de la page.
- Comptes de démonstration et classement rempli dès l'installation.
- Tests du moteur, de l'API et des images ; installation complète dans la CI.

### Modifié
- La température, la porte des serveurs et la coupure de courant sont calculées par le serveur.
- Les trois monstres des portes partagent `DoorAnimatronic` ; `main.js` (1 400 lignes) est découpé en modules.
- Le jeu et l'API partagent la même adresse grâce à nginx. Les autres sites n'ont plus accès à l'API.
- Sans `JWT_SECRET`, le secret est aléatoire. Outils de développement réservés à `DEV_PLAYERS`.
- Spring Boot 3.5 et pilote MariaDB.
- Images de 185 Mo ramenées à 6 Mo : une caméra ne reste plus noire au premier regard.
- README illustré par le vrai jeu, avec un plan animé des trajets.

### Retiré
- L'export de la base de l'IUT, avec ses vrais comptes, est remplacé par un schéma et des comptes de démonstration.

## [1.1.0] - 2026-12-14
### Ajouté & Sécurisé
- Externalisation du secret JWT (`@Value("${jwt.secret}")` dans `JwtUtil.java`) et de la configuration MySQL/MariaDB via variables d'environnement (`.env.example`).
- Thread-safety renforcée dans `GameState` (`ConcurrentHashMap` + `Collections.synchronizedList`).
- Endpoint `/api/health` (`HealthController`) + healthcheck Docker Compose.
- Validation des entrées sur `/api/auth/register` et bornage de `devSetNight`, messages explicites sur `orElseThrow`.
- Configuration H2 dédiée aux tests (`src/test/resources/application.properties`), tests unitaires étendus (`JwtUtilTest`, `GameStateTest`), `Makefile`, `LICENSE`, CI GitHub Actions et README animé.
