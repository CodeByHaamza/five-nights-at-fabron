# Changelog

## [1.1.0] - 2026-12-14
### Ajouté & Sécurisé
- Externalisation du secret JWT (`@Value("${jwt.secret}")` dans `JwtUtil.java`) et de la configuration MySQL/MariaDB via variables d'environnement (`.env.example`).
- Thread-safety renforcée dans `GameState` (`ConcurrentHashMap` + `Collections.synchronizedList`).
- Endpoint `/api/health` (`HealthController`) + healthcheck Docker Compose.
- Validation des entrées sur `/api/auth/register` et bornage de `devSetNight`, messages explicites sur `orElseThrow`.
- Configuration H2 dédiée aux tests (`src/test/resources/application.properties`), tests unitaires étendus (`JwtUtilTest`, `GameStateTest`), `Makefile`, `LICENSE`, CI GitHub Actions et README animé.
