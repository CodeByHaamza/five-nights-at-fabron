package fr.univ.fabron.fnaf_fabron.game;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.univ.fabron.fnaf_fabron.game.GameState.Status;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private static final PlayerActions BOTH_DOORS = new PlayerActions(true, true, null, null, null);
    private static final PlayerActions EVERYTHING_CLOSED = new PlayerActions(true, true, true, null, null);

    private static GameState night(int level, LoadedDice dice) { return new GameState(level, dice); }

    private static PlayerActions camera(String id) { return new PlayerActions(null, null, null, id, null); }

    private static String where(GameState state, String name) {
        return state.getAnimatronics().get(name).getCurrentLocation();
    }

    @Test
    @DisplayName("Les quatre animatroniques attendent à leur poste de départ")
    void everyoneStartsAtSpawn() {
        GameState state = night(3, LoadedDice.CALM);

        assertEquals(List.of("Bluebear", "Redbear", "Oneeyed", "Burncap"), List.copyOf(state.getAnimatronics().keySet()));
        assertEquals("ext_03", where(state, "Bluebear"));
        assertEquals("ext_01_0", where(state, "Burncap"));
    }

    @Test
    @DisplayName("Sans attaque, la nuit est gagnée à 6 h, pas avant")
    void winsAtSixAm() {
        GameState state = night(1, LoadedDice.CALM);

        state.advanceTo(GameState.NIGHT_MILLIS - 1);
        assertEquals(Status.PLAYING, state.getStatus());
        assertEquals(5, state.currentHour());

        state.advanceTo(GameState.NIGHT_MILLIS);
        assertEquals(Status.WON, state.getStatus());
        assertEquals(6, state.currentHour());
    }

    @Test
    @DisplayName("Un joueur qui ne répond plus pendant six minutes ne gagne pas")
    void silenceDoesNotWin() {
        GameState state = night(1, LoadedDice.HUNGRY);

        state.advanceTo(GameState.NIGHT_MILLIS);

        assertEquals(Status.JUMPSCARE, state.getStatus());
        assertEquals("Bluebear", state.getJumpscareAnimatronic());
        assertEquals("office", where(state, "Bluebear"));
    }

    @Test
    @DisplayName("Rattraper le temps d'un coup ou seconde par seconde donne la même nuit")
    void catchingUpChangesNothing() {
        for (int seed = 0; seed < 50; seed++) {
            GameState polled = new GameState(6, new Random(seed));
            GameState silent = new GameState(6, new Random(seed));
            for (long at = 0; at <= GameState.NIGHT_MILLIS; at += 1000) polled.advanceTo(at);
            silent.advanceTo(GameState.NIGHT_MILLIS);

            assertEquals(polled.now(), silent.now());
            assertEquals(polled.getStatus(), silent.getStatus());
            assertEquals(polled.getJumpscareAnimatronic(), silent.getJumpscareAnimatronic());
        }
    }

    @Test
    @DisplayName("Porte fermée trois secondes : Bluebear repart au CROUS")
    void closedDoorSendsBluebearBack() {
        GameState state = night(1, LoadedDice.HUNGRY);
        while (!where(state, "Bluebear").equals("porte_droite")) state.advanceTo(state.now() + 1000);

        state.apply(BOTH_DOORS);
        state.advanceTo(state.now() + 3000);
        assertEquals("porte_droite", where(state, "Bluebear"));
        state.advanceTo(state.now() + 1000);
        assertEquals("ext_03", where(state, "Bluebear"));
    }

    @Test
    @DisplayName("Tout fermer fait sauter le disjoncteur, et Oneeyed arrive")
    void closingEverythingCausesABlackout() {
        GameState state = night(1, LoadedDice.CALM);
        state.apply(EVERYTHING_CLOSED);

        while (!state.getPowerRoom().isBlackout()) state.advanceTo(state.now() + 1000);
        assertEquals(40_000, state.now(), "2,5 % par seconde : 100 % au bout de 40 s");

        state.apply(new PlayerActions(false, false, false, null, null));
        assertTrue(state.isLeftDoorClosed(), "Dans le noir, plus rien ne répond");

        state.advanceTo(state.now() + 7000);
        assertEquals(Status.JUMPSCARE, state.getStatus());
        assertEquals("Oneeyed", state.getJumpscareAnimatronic());
    }

    @Test
    @DisplayName("La caméra seule empêche de refroidir sans chauffer")
    void cameraKeepsTheHeat() {
        GameState state = night(1, LoadedDice.CALM);
        state.apply(BOTH_DOORS);
        state.advanceTo(20_000);
        assertEquals(10, state.getPowerRoom().getTemperature(), 1e-9);

        state.apply(new PlayerActions(false, false, null, "int_02", null));
        state.advanceTo(40_000);
        assertEquals(10, state.getPowerRoom().getTemperature(), 1e-9);

        state.apply(camera(""));
        state.advanceTo(45_000);
        assertEquals(5, state.getPowerRoom().getTemperature(), 1e-9);
    }

    @Test
    @DisplayName("La porte des serveurs se ferme seule et chauffe jusqu'à sa réouverture")
    void serverDoorHeatsUntilReopened() {
        GameState state = night(1, new LoadedDice(false, true));
        state.advanceTo(8000);
        assertFalse(state.getPowerRoom().isDoorOpen());
        assertEquals(0.5, state.getPowerRoom().getTemperature(), 1e-9);

        state.apply(new PlayerActions(null, null, null, null, true));
        assertTrue(state.getPowerRoom().isDoorOpen());
    }

    @Test
    @DisplayName("Observer Burncap le fige sur la façade")
    void watchingBurncapFreezesHim() {
        GameState watched = night(2, LoadedDice.HUNGRY);
        watched.apply(new PlayerActions(true, true, null, "ext_01", null));
        watched.advanceTo(30_000);
        assertEquals("ext_01_0", where(watched, "Burncap"));

        GameState ignored = night(2, LoadedDice.HUNGRY);
        ignored.apply(BOTH_DOORS);
        ignored.advanceTo(20_000);
        assertEquals("ext_01_2", where(ignored, "Burncap"));
    }

    @Test
    @DisplayName("Deux monstres n'occupent jamais la même pièce, et aucun ne disparaît")
    void roomsAreNeverShared() {
        for (int seed = 0; seed < 200; seed++) {
            GameState state = new GameState(10, new Random(seed));
            state.apply(BOTH_DOORS);
            while (state.getStatus() == Status.PLAYING) {
                state.advanceTo(state.now() + 1000);
                if (state.getStatus() != Status.PLAYING) break;
                var seen = new HashSet<String>();
                for (Animatronic animatronic : state.getAnimatronics().values()) {
                    String room = animatronic.getCurrentLocation();
                    assertNotEquals("office", room, "Entré dans le bureau sans fin de partie");
                    assertTrue(room.equals("ext_03") || seen.add(room), "Pièce partagée : " + room);
                }
            }
        }
    }

    @Test
    @DisplayName("Les sons ne sont transmis qu'une fois")
    void eventsAreDrained() {
        GameState state = night(1, LoadedDice.CALM);
        state.triggerEvent("sfx_window_knock");

        assertEquals(List.of("sfx_window_knock"), state.consumeEvents());
        assertTrue(state.consumeEvents().isEmpty());
    }
}
