package fr.univ.fabron.fnaf_fabron.auth;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;
import fr.univ.fabron.fnaf_fabron.score.Score;
import fr.univ.fabron.fnaf_fabron.score.ScoreRepository;

/** Inscription et connexion des joueurs. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Pattern USERNAME = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N} ._-]{1,19}");
    private static final int MIN_PASSWORD_LENGTH = 4;
    /** BCrypt ignore ce qui dépasse 72 octets. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final PlayerRepository playerRepository;
    private final ScoreRepository scoreRepository;
    private final PlayerRegistration registration;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final DevPlayers devPlayers;

    public AuthController(PlayerRepository playerRepository, ScoreRepository scoreRepository,
                          PlayerRegistration registration, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                          DevPlayers devPlayers) {
        this.playerRepository = playerRepository;
        this.scoreRepository = scoreRepository;
        this.registration = registration;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.devPlayers = devPlayers;
    }

    public record AuthRequest(String username, String password) { }

    public record AuthResponse(String token, String username, int maxNight, int bestScore, int currentNight, boolean dev) { }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody AuthRequest request) {
        String username = clean(request.username());
        if (!USERNAME.matcher(username).matches()) {
            throw badRequest("Pseudo de 2 à 20 caractères : lettres, chiffres, espaces, points et tirets.");
        }
        if (!isAcceptable(request.password())) {
            throw badRequest("Mot de passe de 4 à 72 caractères.");
        }
        if (playerRepository.findByUsername(username).isPresent()) throw usernameTaken();

        try {
            Score score = registration.register(username, passwordEncoder.encode(request.password()));
            return respond(score.getPlayer(), score);
        } catch (DataIntegrityViolationException simultaneous) {
            throw usernameTaken(); // Deux inscriptions au même instant : la base tranche.
        }
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        Player player = playerRepository.findByUsername(clean(request.username()))
                .filter(found -> request.password() != null
                        && passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects !"));
        Score score = scoreRepository.findById(player.getId()).orElseGet(() -> new Score(player, 0, 1));
        return respond(player, score);
    }

    private AuthResponse respond(Player player, Score score) {
        return new AuthResponse(jwtUtil.generateToken(player.getUsername()), player.getUsername(),
                score.getMaxNight(), score.getScoreValue(), player.getCurrentNight(), devPlayers.contains(player));
    }

    private static String clean(String username) { return username == null ? "" : username.strip(); }

    private static boolean isAcceptable(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
    }

    private static ResponseStatusException usernameTaken() { return badRequest("Nom d'utilisateur déjà pris !"); }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
