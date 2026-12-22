package fr.univ.fabron.fnaf_fabron.auth;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import fr.univ.fabron.fnaf_fabron.auth.AuthController.AuthRequest;
import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;
import fr.univ.fabron.fnaf_fabron.score.Score;
import fr.univ.fabron.fnaf_fabron.score.ScoreRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private PlayerRepository playerRepository;
    @Mock private ScoreRepository scoreRepository;
    @Mock private PlayerRegistration registration;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;

    private AuthController authController;
    private Player player;

    @BeforeEach
    void setUp() {
        authController = new AuthController(playerRepository, scoreRepository, registration,
                passwordEncoder, jwtUtil, new DevPlayers(Set.of()));
        player = new Player();
        player.setId(1L);
        player.setUsername("Nathan");
        player.setPassword("hashedPassword");
        player.setCurrentNight(2);
    }

    @Test
    @DisplayName("Connexion : le jeton et la progression sont renvoyés")
    void loginReturnsTokenAndProgress() {
        when(playerRepository.findByUsername("Nathan")).thenReturn(Optional.of(player));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("Nathan")).thenReturn("fake-jwt-token");
        when(scoreRepository.findById(1L)).thenReturn(Optional.of(new Score(player, 5000, 3)));

        var response = authController.login(new AuthRequest("Nathan", "password123"));

        assertEquals(new AuthController.AuthResponse("fake-jwt-token", "Nathan", 3, 5000, 2, false), response);
    }

    @Test
    @DisplayName("Connexion : 401 si le mot de passe est faux")
    void loginRejectsWrongPassword() {
        when(playerRepository.findByUsername("Nathan")).thenReturn(Optional.of(player));
        when(passwordEncoder.matches("wrongPass", "hashedPassword")).thenReturn(false);

        assertRefused(HttpStatus.UNAUTHORIZED, () -> authController.login(new AuthRequest("Nathan", "wrongPass")));
    }

    @Test
    @DisplayName("Inscription : 400 si le pseudo est déjà pris")
    void registerRejectsKnownUsername() {
        when(playerRepository.findByUsername("Nathan")).thenReturn(Optional.of(player));

        assertRefused(HttpStatus.BAD_REQUEST, () -> authController.register(new AuthRequest("Nathan", "password")));
    }

    @Test
    @DisplayName("Inscription : 400 aussi quand deux joueurs prennent le même pseudo au même instant")
    void registerHandlesSimultaneousSignups() {
        when(playerRepository.findByUsername("Nathan")).thenReturn(Optional.empty());
        when(registration.register(any(), any())).thenThrow(new DataIntegrityViolationException("doublon"));

        assertRefused(HttpStatus.BAD_REQUEST, () -> authController.register(new AuthRequest("Nathan", "password")));
    }

    private static void assertRefused(HttpStatus expected, Runnable call) {
        var error = assertThrows(ResponseStatusException.class, call::run);
        assertEquals(expected, error.getStatusCode());
    }
}
