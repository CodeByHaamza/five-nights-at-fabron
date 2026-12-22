-- Base de Five Nights at Fabron, avec trois comptes de démonstration.
-- Mot de passe de ces comptes : demo1234. À ne pas utiliser sur un serveur public.

SET NAMES utf8mb4;

CREATE TABLE players (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  username      VARCHAR(255) NOT NULL,
  password      VARCHAR(255) NOT NULL,
  current_night INT          NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_players_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Le meilleur score partage la clé primaire de son joueur.
CREATE TABLE scores (
  id          BIGINT NOT NULL,
  score_value INT    NOT NULL,
  max_night   INT    NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_scores_player FOREIGN KEY (id) REFERENCES players (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE game_sessions (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  player_id   BIGINT      NOT NULL,
  night_level INT         NOT NULL,
  active      BIT(1)      NOT NULL,
  start_time  DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_sessions_player (player_id),
  CONSTRAINT fk_sessions_player FOREIGN KEY (player_id) REFERENCES players (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO players (id, username, password, current_night) VALUES
  (1, 'Gardien de nuit', '$2y$10$5eAuKjSKX3GxibuH8rp3EOkxH0DRw9c8Ji6NCM/Q/X4sKOxCLS0T2', 1),
  (2, 'Veilleuse',       '$2y$10$5eAuKjSKX3GxibuH8rp3EOkxH0DRw9c8Ji6NCM/Q/X4sKOxCLS0T2', 3),
  (3, 'Stagiaire',       '$2y$10$5eAuKjSKX3GxibuH8rp3EOkxH0DRw9c8Ji6NCM/Q/X4sKOxCLS0T2', 1);

INSERT INTO scores (id, score_value, max_night) VALUES
  (1, 4350, 5),
  (2, 2000, 3),
  (3,  410, 1);
