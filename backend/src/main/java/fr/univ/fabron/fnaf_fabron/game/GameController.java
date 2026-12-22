package fr.univ.fabron.fnaf_fabron.game;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univ.fabron.fnaf_fabron.auth.CurrentPlayer;
import fr.univ.fabron.fnaf_fabron.game.NightRecorder.Progress;
import fr.univ.fabron.fnaf_fabron.player.Player;

/** Les trois gestes d'un joueur : prendre son poste, se synchroniser, abandonner. */
@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameEngineService engine;

    public GameController(GameEngineService engine) {
        this.engine = engine;
    }

    @PostMapping("/start")
    public GameEngineService.Started start(@CurrentPlayer Player player) {
        return engine.start(player.getId());
    }

    @PostMapping("/state")
    public StateResponse state(@CurrentPlayer Player player, @RequestBody(required = false) PlayerActions actions) {
        return engine.sync(player.getId(), actions, StateResponse::of).orElseThrow(GameController::noGame);
    }

    @PostMapping("/gameover")
    public Progress giveUp(@CurrentPlayer Player player) {
        return engine.giveUp(player.getId());
    }

    static ResponseStatusException noGame() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Aucune nuit en cours.");
    }
}
