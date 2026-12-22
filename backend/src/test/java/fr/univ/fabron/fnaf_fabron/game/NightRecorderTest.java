package fr.univ.fabron.fnaf_fabron.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import fr.univ.fabron.fnaf_fabron.game.NightRecorder.Progress;
import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({NightRecorder.class, MutableClock.class})
class NightRecorderTest {

    @Autowired private NightRecorder recorder;
    @Autowired private PlayerRepository players;
    @Autowired private GameSessionRepository sessions;

    private Player player;

    @BeforeEach
    void setUp() {
        Player created = new Player();
        created.setUsername("gardien");
        created.setPassword("hash");
        created.setCurrentNight(3);
        player = players.save(created);
    }

    @Test
    @DisplayName("Une victoire ouvre la nuit suivante et ferme la session")
    void win() {
        assertEquals(3, recorder.open(player.getId()));
        assertEquals(1, sessions.findByPlayerAndActiveTrue(player).size());

        assertEquals(new Progress(4, 3000, 4), recorder.win(player.getId(), 3));
        assertTrue(sessions.findByPlayerAndActiveTrue(player).isEmpty());
    }

    @Test
    @DisplayName("Une défaite compte la moitié de nuit survécue, ramène à la nuit 1 et garde les records")
    void lose() {
        recorder.win(player.getId(), 3);

        assertEquals(new Progress(1, 3500, 4), recorder.lose(player.getId(), 4, GameState.NIGHT_MILLIS / 2));
        assertEquals(new Progress(1, 3500, 4), recorder.lose(player.getId(), 1, 1000));
    }

    @Test
    @DisplayName("Un joueur n'a jamais deux sessions ouvertes")
    void openClosesPrevious() {
        recorder.open(player.getId());
        recorder.open(player.getId());
        assertEquals(1, sessions.findByPlayerAndActiveTrue(player).size());
    }
}
