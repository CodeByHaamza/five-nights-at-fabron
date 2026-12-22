package fr.univ.fabron.fnaf_fabron.game;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;
import fr.univ.fabron.fnaf_fabron.score.Score;
import fr.univ.fabron.fnaf_fabron.score.ScoreRepository;

/** Écrit en base le début et l'issue de chaque nuit. */
@Service
@Transactional
public class NightRecorder {

    private static final int POINTS_PER_NIGHT = 1000;

    private final GameSessionRepository sessions;
    private final PlayerRepository players;
    private final ScoreRepository scores;
    private final Clock clock;

    public NightRecorder(GameSessionRepository sessions, PlayerRepository players, ScoreRepository scores, Clock clock) {
        this.sessions = sessions;
        this.players = players;
        this.scores = scores;
        this.clock = clock;
    }

    /** Progression d'un joueur après une nuit. */
    public record Progress(int currentNight, int bestScore, int maxNight) { }

    /** Ouvre une session et renvoie le numéro de la nuit à jouer. */
    public int open(Long playerId) {
        Player player = player(playerId);
        closeSessions(player);

        GameSession session = new GameSession();
        session.setPlayer(player);
        session.setNightLevel(player.getCurrentNight());
        session.setActive(true);
        session.setStartTime(LocalDateTime.now(clock));
        sessions.save(session);
        return player.getCurrentNight();
    }

    /** Nuit gagnée : le joueur passe à la suivante. */
    public Progress win(Long playerId, int night) {
        return finish(playerId, night * POINTS_PER_NIGHT, night + 1);
    }

    /** Nuit perdue : les nuits terminées et la fraction survécue comptent, puis retour à la nuit 1. */
    public Progress lose(Long playerId, int night, long survivedMillis) {
        int partial = (int) (survivedMillis * POINTS_PER_NIGHT / GameState.NIGHT_MILLIS);
        return finish(playerId, (night - 1) * POINTS_PER_NIGHT + partial, 1);
    }

    @Transactional(readOnly = true)
    public Progress current(Long playerId) {
        Player player = player(playerId);
        return progress(player, score(player));
    }

    private Progress finish(Long playerId, int points, int nextNight) {
        Player player = player(playerId);
        closeSessions(player);
        player.setCurrentNight(nextNight);
        players.save(player);

        Score score = score(player);
        score.setScoreValue(Math.max(score.getScoreValue(), points));
        score.setMaxNight(Math.max(score.getMaxNight(), nextNight));
        scores.save(score);
        return progress(player, score);
    }

    private void closeSessions(Player player) {
        List<GameSession> open = sessions.findByPlayerAndActiveTrue(player);
        open.forEach(session -> session.setActive(false));
        sessions.saveAll(open);
    }

    private Player player(Long id) {
        return players.findById(id).orElseThrow(() -> new IllegalStateException("Joueur introuvable : " + id));
    }

    private Score score(Player player) {
        return scores.findById(player.getId()).orElseGet(() -> new Score(player, 0, 1));
    }

    private static Progress progress(Player player, Score score) {
        return new Progress(player.getCurrentNight(), score.getScoreValue(), score.getMaxNight());
    }
}
