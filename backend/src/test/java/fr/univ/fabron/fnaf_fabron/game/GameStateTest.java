package fr.univ.fabron.fnaf_fabron.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    @Test
    @DisplayName("Initialise les 4 animatroniques attendus pour la nuit demandée")
    void shouldInitializeAllFourAnimatronics() {
        GameState state = new GameState(2);

        assertEquals(4, state.getAnimatronics().size());
        assertTrue(state.getAnimatronics().containsKey("Bluebear"));
        assertTrue(state.getAnimatronics().containsKey("Redbear"));
        assertTrue(state.getAnimatronics().containsKey("Burncap"));
        assertTrue(state.getAnimatronics().containsKey("Oneeyed"));
    }

    @Test
    @DisplayName("consumeEvents retourne et vide la file d'événements")
    void consumeEventsShouldDrainQueue() {
        GameState state = new GameState(1);
        state.triggerEvent("sfx_footsteps");
        state.triggerEvent("sfx_window_knock");

        List<String> first = state.consumeEvents();
        assertEquals(List.of("sfx_footsteps", "sfx_window_knock"), first);
        assertTrue(state.consumeEvents().isEmpty());
    }
}
