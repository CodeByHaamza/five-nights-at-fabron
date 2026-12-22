# Contribuer

```bash
docker compose up --build   # http://localhost:3000
make test
```

## Conventions

- **Règle du jeu** : dans le serveur (`game/`), jamais dans le navigateur, qui se contente d'afficher.
- **Temps** : toujours `Clock` ou `GameState.now()`, pour que les tests puissent l'avancer.
- **Front** : modules ES sans dépendance. Un texte venu du serveur s'affiche avec `textContent`.
- **Nouvelle image** : elle se choisit dans `frontend/js/scenes.js`, vérifié par les tests.
- **Commits** : [Conventional Commits](https://www.conventionalcommits.org/fr/) en français, un sujet par commit.
- **Bug corrigé** : un test qui échoue sans la correction.
