package fr.univ.fabron.fnaf_fabron.score;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Le classement public. */
@RestController
@RequestMapping("/api/leaderboard")
public class ScoreController {

    private final ScoreRepository scoreRepository;

    public ScoreController(ScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    public record LeaderboardEntryDTO(String playerName, int scoreValue, int maxNight) { }

    /** Les dix meilleurs joueurs. */
    @GetMapping
    public List<LeaderboardEntryDTO> getLeaderboard() {
        return scoreRepository.findTop10ByOrderByScoreValueDesc().stream()
                .map(score -> new LeaderboardEntryDTO(
                        score.getPlayer().getUsername(), score.getScoreValue(), score.getMaxNight()))
                .toList();
    }
}
