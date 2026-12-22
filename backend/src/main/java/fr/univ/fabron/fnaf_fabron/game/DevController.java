package fr.univ.fabron.fnaf_fabron.game;

import java.util.Map;
import java.util.function.Consumer;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univ.fabron.fnaf_fabron.auth.CurrentPlayer;
import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;

/** Outils de développement, réservés aux comptes listés dans {@code DEV_PLAYERS} (voir SecurityConfig). */
@RestController
@RequestMapping("/api/game/dev")
public class DevController {

    private final GameEngineService engine;
    private final PlayerRepository players;

    public DevController(GameEngineService engine, PlayerRepository players) {
        this.engine = engine;
        this.players = players;
    }

    public record MoveRequest(String animatronic, boolean forward) { }
    public record JumpscareRequest(String animatronic) { }
    public record NightRequest(int night) { }

    @PostMapping("/move")
    public Map<String, String> move(@CurrentPlayer Player player, @RequestBody MoveRequest request) {
        tamper(player, state -> {
            Animatronic animatronic = find(state, request.animatronic());
            if (request.forward()) animatronic.advance(state);
            else animatronic.stepBack(state);
        });
        return Map.of("message", request.animatronic() + " déplacé");
    }

    @PostMapping("/jumpscare")
    public Map<String, String> jumpscare(@CurrentPlayer Player player, @RequestBody JumpscareRequest request) {
        tamper(player, state -> find(state, request.animatronic()).attack(state));
        return Map.of("message", request.animatronic() + " attaque");
    }

    @PostMapping("/set-night")
    public Map<String, Integer> setNight(@CurrentPlayer Player player, @RequestBody NightRequest request) {
        int night = Math.max(1, Math.min(request.night(), GameState.MAX_DIFFICULTY));
        engine.discard(player.getId());
        player.setCurrentNight(night);
        players.save(player);
        return Map.of("night", night);
    }

    private void tamper(Player player, Consumer<GameState> change) {
        if (!engine.tamper(player.getId(), change)) throw GameController.noGame();
    }

    private static Animatronic find(GameState state, String name) {
        Animatronic animatronic = name == null ? null : state.getAnimatronics().get(name);
        if (animatronic == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Animatronique inconnu.");
        return animatronic;
    }
}
