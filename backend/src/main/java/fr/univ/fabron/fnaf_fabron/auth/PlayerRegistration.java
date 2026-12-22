package fr.univ.fabron.fnaf_fabron.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;
import fr.univ.fabron.fnaf_fabron.score.Score;
import fr.univ.fabron.fnaf_fabron.score.ScoreRepository;

/** Crée un joueur et son score ensemble, ou rien du tout. */
@Service
public class PlayerRegistration {

    private final PlayerRepository players;
    private final ScoreRepository scores;

    public PlayerRegistration(PlayerRepository players, ScoreRepository scores) {
        this.players = players;
        this.scores = scores;
    }

    @Transactional
    public Score register(String username, String passwordHash) {
        Player player = new Player();
        player.setUsername(username);
        player.setPassword(passwordHash);
        return scores.save(new Score(players.save(player), 0, 1));
    }
}
