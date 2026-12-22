package fr.univ.fabron.fnaf_fabron.game;

import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import fr.univ.fabron.fnaf_fabron.game.NightRecorder.Progress;

/**
 * Garde en mémoire vive la nuit en cours de chaque joueur et enregistre son issue, une seule fois.
 *
 * <p>Toutes les opérations sur une partie prennent son verrou : deux requêtes simultanées d'un même
 * joueur ne peuvent ni corrompre la simulation ni compter deux fois une victoire.
 */
@Service
public class GameEngineService {

    /** Une partie oubliée est réglée puis libérée quand la nuit est finie depuis ce délai. */
    static final long KEEP_AFTER_END_MILLIS = 5 * 60_000L;

    private final Map<Long, RunningNight> nights = new ConcurrentHashMap<>();
    private final NightRecorder recorder;
    private final Clock clock;

    public GameEngineService(NightRecorder recorder, Clock clock) {
        this.recorder = recorder;
        this.clock = clock;
    }

    /** Photographie d'une partie. {@code progress} n'est renseigné qu'une fois la nuit terminée. */
    public record Snapshot(GameState state, Progress progress) { }

    /** @param resumed {@code true} si une nuit déjà en cours a été reprise */
    public record Started(int night, boolean resumed) { }

    /**
     * Commence une nuit, ou reprend celle qui est en cours : recharger la page ne permet pas
     * d'échapper à un monstre.
     */
    public Started start(Long playerId) {
        boolean[] resumed = {false};
        RunningNight night = nights.compute(playerId, (id, current) -> {
            resumed[0] = current != null && current.isStillPlaying();
            return resumed[0] ? current : new RunningNight(id, new GameState(recorder.open(id), new Random()));
        });
        return new Started(night.state.getNightLevel(), resumed[0]);
    }

    /**
     * Rattrape le temps écoulé, applique les gestes du joueur puis lit le résultat.
     *
     * @return le résultat de {@code reader}, ou vide si le joueur n'a pas de partie
     */
    public <T> Optional<T> sync(Long playerId, PlayerActions actions, Function<Snapshot, T> reader) {
        RunningNight night = nights.get(playerId);
        if (night == null) return Optional.empty();
        synchronized (night) {
            night.startClock();
            night.catchUp();
            night.state.apply(actions);
            return Optional.of(reader.apply(new Snapshot(night.state, night.progress)));
        }
    }

    /** Le joueur abandonne son poste : la nuit est perdue, sauf si son issue était déjà connue. */
    public Progress giveUp(Long playerId) {
        RunningNight night = nights.get(playerId);
        if (night == null) return recorder.current(playerId);
        synchronized (night) {
            night.catchUp();
            if (night.progress == null) {
                night.state.jumpscare(null);
                night.settle();
            }
            return night.progress;
        }
    }

    /** Agit directement sur la partie (outils de développement). */
    public boolean tamper(Long playerId, Consumer<GameState> change) {
        RunningNight night = nights.get(playerId);
        if (night == null) return false;
        synchronized (night) {
            night.catchUp();
            change.accept(night.state);
            night.settle();
            return true;
        }
    }

    /** Oublie la partie en cours sans l'enregistrer (outils de développement). */
    public void discard(Long playerId) { nights.remove(playerId); }

    /** Règle et libère les parties dont le joueur est parti. */
    @Scheduled(fixedDelay = 60_000)
    void sweep() {
        for (Long playerId : nights.keySet()) {
            nights.computeIfPresent(playerId, (id, night) -> {
                synchronized (night) {
                    if (clock.millis() - night.lastStart() < GameState.NIGHT_MILLIS + KEEP_AFTER_END_MILLIS) return night;
                    night.catchUp();
                    return null;
                }
            });
        }
    }

    int size() { return nights.size(); }

    private final class RunningNight {
        private final Long playerId;
        private final GameState state;
        private final long createdAt = clock.millis();
        /** L'horloge démarre à la première synchronisation : l'introduction ne compte pas dans la nuit. */
        private long startedAt = -1;
        private Progress progress;

        RunningNight(Long playerId, GameState state) {
            this.playerId = playerId;
            this.state = state;
        }

        void startClock() {
            if (startedAt < 0) startedAt = clock.millis();
        }

        long lastStart() { return startedAt < 0 ? createdAt : startedAt; }

        void catchUp() {
            if (startedAt < 0) return;
            state.advanceTo(clock.millis() - startedAt);
            settle();
        }

        synchronized boolean isStillPlaying() {
            catchUp();
            return progress == null;
        }

        /** Enregistre l'issue de la nuit la première fois qu'elle est connue. */
        void settle() {
            if (progress != null) return;
            switch (state.getStatus()) {
                case WON -> progress = recorder.win(playerId, state.getNightLevel());
                case JUMPSCARE -> progress = recorder.lose(playerId, state.getNightLevel(), state.now());
                case PLAYING -> { }
            }
        }
    }
}
