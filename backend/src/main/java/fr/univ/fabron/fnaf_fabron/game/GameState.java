package fr.univ.fabron.fnaf_fabron.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/**
 * Une nuit de garde, simulée seconde par seconde.
 *
 * <p>La nuit possède sa propre horloge ({@link #now()}, en millisecondes depuis minuit).
 * {@link #advanceTo(long)} rejoue toutes les secondes écoulées depuis le dernier appel : un client
 * qui cesse d'interroger le serveur retrouve donc les monstres là où ils seraient arrivés.
 *
 * <p>La classe n'est pas synchronisée : {@link GameEngineService} garantit qu'un seul thread à la
 * fois manipule une partie.
 */
public class GameState {

    public enum Status { PLAYING, JUMPSCARE, WON }

    public static final int SECONDS_PER_HOUR = 60;
    public static final int NIGHT_HOURS = 6;
    public static final long NIGHT_MILLIS = NIGHT_HOURS * SECONDS_PER_HOUR * 1000L;

    /** Au-delà de cette nuit, la difficulté n'augmente plus. */
    static final int MAX_DIFFICULTY = 10;
    private static final long TICK_MILLIS = 1000;

    private final int nightLevel;
    private final RandomGenerator random;
    private final Map<String, Animatronic> animatronics = new LinkedHashMap<>();
    private final PowerRoom powerRoom;

    private long now = 0;
    private Status status = Status.PLAYING;
    private String jumpscareAnimatronic;

    private boolean leftDoorClosed;
    private boolean rightDoorClosed;
    private boolean windowClosed;
    private String currentCamera = "";

    /** Sons à jouer côté client, vidés à chaque synchronisation. */
    private final List<String> events = new ArrayList<>();

    public GameState(int nightLevel, RandomGenerator random) {
        this.nightLevel = nightLevel;
        this.random = random;
        this.powerRoom = new PowerRoom(nightLevel, random);
        int aiLevel = Math.min(nightLevel, MAX_DIFFICULTY);
        for (Animatronic animatronic : List.of(
                new Bluebear(aiLevel, random),
                new Redbear(aiLevel, random),
                new Oneeyed(aiLevel, random),
                new Burncap(aiLevel, random))) {
            animatronics.put(animatronic.getName(), animatronic);
        }
    }

    /** Rejoue la nuit jusqu'à l'instant donné (en millisecondes depuis minuit), ou jusqu'à sa fin. */
    public void advanceTo(long elapsedMillis) {
        while (status == Status.PLAYING && now + TICK_MILLIS <= elapsedMillis) {
            now += TICK_MILLIS;
            tick();
        }
    }

    private void tick() {
        if (now >= NIGHT_MILLIS) {
            status = Status.WON;
            return;
        }
        powerRoom.tick(this);
        for (Animatronic animatronic : animatronics.values()) {
            if (status != Status.PLAYING) return;
            animatronic.tick(this);
        }
    }

    /** Applique les gestes du joueur. Pendant une coupure de courant, plus rien ne répond. */
    public void apply(PlayerActions actions) {
        if (actions == null || status != Status.PLAYING || powerRoom.isBlackout()) return;
        if (actions.leftDoorClosed() != null) leftDoorClosed = actions.leftDoorClosed();
        if (actions.rightDoorClosed() != null) rightDoorClosed = actions.rightDoorClosed();
        if (actions.windowClosed() != null) windowClosed = actions.windowClosed();
        if (actions.currentCamera() != null) currentCamera = actions.currentCamera();
        if (Boolean.TRUE.equals(actions.openServerDoor())) powerRoom.openDoor();
    }

    /** Termine la nuit sur l'attaque d'un monstre. */
    public void jumpscare(String animatronic) {
        if (status != Status.PLAYING) return;
        status = Status.JUMPSCARE;
        jumpscareAnimatronic = animatronic;
    }

    /** Le monstre présent dans une pièce, hors celui qui pose la question. Le CROUS accueille tout le monde. */
    Animatronic occupantOf(String room, Animatronic self) {
        if (Animatronic.SPAWN.equals(room)) return null;
        for (Animatronic other : animatronics.values()) {
            if (other != self && other.getCurrentLocation().equals(room)) return other;
        }
        return null;
    }

    boolean isAt(String animatronic, String room) {
        return animatronics.get(animatronic).getCurrentLocation().equals(room);
    }

    void triggerEvent(String name) { events.add(name); }

    public List<String> consumeEvents() {
        List<String> copy = List.copyOf(events);
        events.clear();
        return copy;
    }

    /** L'heure affichée au joueur : 12, puis de 1 à 6. */
    public int currentHour() {
        int hour = (int) (now / 1000 / SECONDS_PER_HOUR);
        return hour == 0 ? 12 : hour;
    }

    public long now() { return now; }
    public int getNightLevel() { return nightLevel; }
    public Status getStatus() { return status; }
    public String getJumpscareAnimatronic() { return jumpscareAnimatronic; }
    public Map<String, Animatronic> getAnimatronics() { return animatronics; }
    public PowerRoom getPowerRoom() { return powerRoom; }
    public boolean isLeftDoorClosed() { return leftDoorClosed; }
    public boolean isRightDoorClosed() { return rightDoorClosed; }
    public boolean isWindowClosed() { return windowClosed; }
    public String getCurrentCamera() { return currentCamera; }
}
