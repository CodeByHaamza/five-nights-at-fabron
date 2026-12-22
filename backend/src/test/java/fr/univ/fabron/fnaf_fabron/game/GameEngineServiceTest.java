package fr.univ.fabron.fnaf_fabron.game;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.univ.fabron.fnaf_fabron.game.GameEngineService.Snapshot;
import fr.univ.fabron.fnaf_fabron.game.GameState.Status;
import fr.univ.fabron.fnaf_fabron.game.NightRecorder.Progress;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class GameEngineServiceTest {

    private static final Long PLAYER = 1L;
    private static final Progress LOST = new Progress(1, 500, 1);

    private final NightRecorder recorder = mock(NightRecorder.class);
    private final MutableClock clock = new MutableClock();
    private final GameEngineService engine = new GameEngineService(recorder, clock);

    @BeforeEach
    void setUp() {
        when(recorder.open(PLAYER)).thenReturn(3);
        when(recorder.lose(anyLong(), anyInt(), anyLong())).thenReturn(LOST);
        when(recorder.win(anyLong(), anyInt())).thenReturn(new Progress(4, 3000, 4));
    }

    private Snapshot sync() { return engine.sync(PLAYER, null, snapshot -> snapshot).orElseThrow(); }

    @Test
    @DisplayName("Sans partie commencée, il n'y a rien à synchroniser")
    void nothingToSyncBeforeStart() {
        assertTrue(engine.sync(PLAYER, null, snapshot -> snapshot).isEmpty());
    }

    @Test
    @DisplayName("L'introduction ne compte pas dans la nuit")
    void clockStartsAtFirstSync() {
        engine.start(PLAYER);
        clock.advance(Duration.ofSeconds(20));
        assertEquals(0, sync().state().now());

        clock.advance(Duration.ofSeconds(10));
        assertEquals(10_000, sync().state().now());
    }

    @Test
    @DisplayName("Recharger la page reprend la nuit en cours au lieu d'en offrir une neuve")
    void restartingResumesTheNight() {
        assertFalse(engine.start(PLAYER).resumed());
        GameState before = sync().state();
        clock.advance(Duration.ofSeconds(2));

        var again = engine.start(PLAYER);
        assertTrue(again.resumed());
        assertEquals(3, again.night());
        assertSame(before, sync().state());
        verify(recorder, times(1)).open(PLAYER);
    }

    @Test
    @DisplayName("L'issue d'une nuit est enregistrée une seule fois, même interrogée de toutes parts")
    void outcomeIsRecordedOnce() throws Exception {
        engine.start(PLAYER);
        sync();
        clock.advance(Duration.ofMinutes(7));

        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Snapshot>> calls = IntStream.range(0, 40).<Callable<Snapshot>>mapToObj(i -> this::sync).toList();
            for (var result : pool.invokeAll(calls)) {
                assertNotEquals(Status.PLAYING, result.get().state().getStatus());
                assertNotNull(result.get().progress());
            }
        } finally {
            pool.shutdownNow();
        }
        int recorded = mockingDetails(recorder).getInvocations().stream()
                .filter(call -> call.getMethod().getName().matches("win|lose")).toList().size();
        assertEquals(1, recorded);
    }

    @Test
    @DisplayName("Abandonner perd la nuit, une seule fois")
    void givingUpIsALoss() {
        engine.start(PLAYER);
        sync();
        clock.advance(Duration.ofSeconds(3));

        assertEquals(LOST, engine.giveUp(PLAYER));
        assertEquals(LOST, engine.giveUp(PLAYER));
        verify(recorder, times(1)).lose(PLAYER, 3, 3000);
        assertFalse(engine.start(PLAYER).resumed());
    }

    @Test
    @DisplayName("Une partie abandonnée est réglée puis libérée de la mémoire")
    void forgottenGamesAreSwept() {
        engine.start(PLAYER);
        sync();
        clock.advance(Duration.ofMinutes(10));
        engine.sweep();
        assertEquals(1, engine.size());

        clock.advance(Duration.ofMinutes(2));
        engine.sweep();
        assertEquals(0, engine.size());
        long recorded = mockingDetails(recorder).getInvocations().stream()
                .filter(call -> call.getMethod().getName().matches("win|lose")).count();
        assertEquals(1, recorded);
    }
}
