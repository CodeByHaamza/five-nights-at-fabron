package fr.univ.fabron.fnaf_fabron;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** L'API vue de l'extérieur : droits, saisies inattendues et déroulé d'une nuit. */
@SpringBootTest(properties = "game.dev-players=Patron")
@AutoConfigureMockMvc
class ApiTest {

    @Autowired private MockMvc mvc;

    private static String newName() { return "j" + UUID.randomUUID().toString().substring(0, 8); }

    private ResultActions call(String url, String token, String body) throws Exception {
        var request = post(url).contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) request.header("Authorization", "Bearer " + token);
        return mvc.perform(request);
    }

    private ResultActions register(String username) throws Exception {
        return call("/api/auth/register", null, "{\"username\":\"" + username + "\",\"password\":\"secret\"}");
    }

    private String tokenOf(String username) throws Exception {
        String json = register(username).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(json).get("token").asText();
    }

    @Test
    @DisplayName("Une nuit commence à minuit, tout le monde au CROUS, et le serveur mesure la température")
    void aNightStarts() throws Exception {
        String token = tokenOf(newName());
        call("/api/game/start", token, "").andExpect(status().isOk())
                .andExpect(jsonPath("$.night").value(1)).andExpect(jsonPath("$.resumed").value(false));
        call("/api/game/state", token, "{\"leftDoorClosed\":true}").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLAYING"))
                .andExpect(jsonPath("$.currentHour").value(12))
                .andExpect(jsonPath("$.temperature").value(0.0))
                .andExpect(jsonPath("$.leftDoorClosed").value(true))
                .andExpect(jsonPath("$.positions.Oneeyed").value("ext_03"))
                .andExpect(jsonPath("$", not(hasKey("progress"))));
    }

    @Test
    @DisplayName("Abandonner ramène à la nuit 1 et la nuit reste terminée")
    void givingUp() throws Exception {
        String token = tokenOf(newName());
        call("/api/game/start", token, "");
        call("/api/game/gameover", token, "").andExpect(status().isOk()).andExpect(jsonPath("$.currentNight").value(1));
        call("/api/game/state", token, "{}").andExpect(jsonPath("$.status").value("JUMPSCARE"))
                .andExpect(jsonPath("$.progress.currentNight").value(1));
    }

    @Test
    @DisplayName("Sans nuit en cours, la synchronisation est refusée")
    void noNight() throws Exception {
        call("/api/game/state", tokenOf(newName()), "{}").andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/game/start", "/api/game/state", "/api/game/gameover", "/api/game/dev/set-night"})
    @DisplayName("Sans jeton valide, le jeu est fermé")
    void gameNeedsAToken(String url) throws Exception {
        call(url, null, "{}").andExpect(status().isUnauthorized());
        call(url, "pas.un.jeton", "{}").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("S'appeler Hamza ne donne pas les outils de développement")
    void aNameIsNotARight() throws Exception {
        String token = tokenOf("Hamza");
        call("/api/game/dev/set-night", token, "{\"night\":10}").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Un compte listé dans DEV_PLAYERS peut choisir sa nuit et déclencher une attaque")
    void devTools() throws Exception {
        String token = tokenOf("Patron");
        call("/api/auth/login", null, "{\"username\":\"Patron\",\"password\":\"secret\"}")
                .andExpect(jsonPath("$.dev").value(true));
        call("/api/game/dev/set-night", token, "{\"night\":4}").andExpect(status().isOk());
        call("/api/game/start", token, "").andExpect(jsonPath("$.night").value(4));
        call("/api/game/dev/move", token, "{\"animatronic\":\"Bluebear\",\"forward\":true}").andExpect(status().isOk());
        call("/api/game/state", token, "{}").andExpect(jsonPath("$.positions.Bluebear").value("ext_02"));
        call("/api/game/dev/jumpscare", token, "{\"animatronic\":\"Casper\"}").andExpect(status().isBadRequest());
        call("/api/game/dev/jumpscare", token, "{\"animatronic\":\"Redbear\"}").andExpect(status().isOk());
        call("/api/game/state", token, "{}").andExpect(jsonPath("$.jumpscareAnimatronic").value("Redbear"))
                .andExpect(jsonPath("$.progress.bestScore").value(3000));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "x", "<img src=x onerror=alert(1)>", "un pseudo beaucoup trop long pour le tableau"})
    @DisplayName("Les pseudos vides, trop longs ou contenant du HTML sont refusés")
    void badUsernames(String username) throws Exception {
        register(username).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Les espaces autour du pseudo ne créent pas un second compte")
    void surroundingSpaces() throws Exception {
        String name = newName();
        register(" " + name + " ").andExpect(status().isOk()).andExpect(jsonPath("$.username").value(name));
        register(name).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Nom d'utilisateur déjà pris !"));
    }

    @Test
    @DisplayName("Des corps de requête inattendus donnent une erreur 400 ou 401, jamais 500")
    void unexpectedBodies() throws Exception {
        String name = newName();
        String token = tokenOf(name);
        call("/api/game/start", token, "");
        call("/api/game/state", token, "{\"leftDoorClosed\":\"oui\"}").andExpect(status().isBadRequest());
        call("/api/game/state", token, "[").andExpect(status().isBadRequest());
        call("/api/auth/login", null, "{\"username\":\"" + name + "\"}").andExpect(status().isUnauthorized());
        call("/api/auth/login", null, "{}").andExpect(status().isUnauthorized());
        call("/api/auth/register", null, "").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Seules les origines connues peuvent appeler l'API depuis un navigateur")
    void cors() throws Exception {
        mvc.perform(get("/api/leaderboard").header("Origin", "https://ailleurs.example")).andExpect(status().isForbidden());
        mvc.perform(get("/api/leaderboard").header("Origin", "http://localhost:5500")).andExpect(status().isOk());
    }
}
