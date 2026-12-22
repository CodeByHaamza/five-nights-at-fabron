# Sécurité

Une faille se signale en privé, par l'onglet
[Security → Report a vulnerability](https://github.com/CodeByHaamza/five-nights-at-fabron/security/advisories/new).

## Ce que le projet garantit

- Les mots de passe sont stockés avec bcrypt.
- Le serveur simule la nuit seul : se taire, recharger la page ou modifier le JavaScript ne fait gagner ni temps ni nuit.
- Les outils de développement sont refusés à tout compte absent de `DEV_PLAYERS`, liste vide par défaut.
- Sans `JWT_SECRET`, un secret aléatoire est tiré à chaque démarrage. Les secrets d'exemple du dépôt sont refusés.

## Ce qu'il ne garantit pas

- Les connexions ne sont pas limitées en nombre d'essais.
- Golden Fabron est tiré au sort dans le navigateur : on peut l'éviter en trichant, sans rien gagner d'autre.
- Les comptes de démonstration ont le mot de passe `demo1234` : à supprimer avant toute mise en ligne.
