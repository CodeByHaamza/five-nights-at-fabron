package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/**
 * La salle des serveurs : température du bureau, porte capricieuse et coupure de courant.
 *
 * <p>Chaque issue fermée réchauffe le local. À 100 %, le disjoncteur saute et Oneeyed arrive.
 */
public class PowerRoom {

    private static final double MAX_TEMPERATURE = 100;
    private static final double PASSIVE_COOLING = 1.0;
    private static final double WINDOW_HEAT = 2.0;
    private static final double SERVER_DOOR_HEAT = 1.5;
    private static final double DOOR_HEAT = 0.75;
    private static final double CAMERA_HEAT = 0.5;

    /** Les nuits 1 à 3 servent d'apprentissage : la difficulté thermique commence ensuite. */
    private static final int LAST_EASY_NIGHT = 3;
    private static final double HEAT_PER_EXTRA_NIGHT = 0.08;

    private static final long DOOR_CHECK_MILLIS = 8_000;
    private static final double DOOR_CLOSE_CHANCE = 0.10;
    private static final double DOOR_CLOSE_CHANCE_PER_EXTRA_NIGHT = 0.03;

    private static final int DARKNESS_MILLIS = 2_000;
    private static final int MIN_SURVIVAL_MILLIS = 5_000;
    private static final int MAX_SURVIVAL_MILLIS = 20_000;

    private final RandomGenerator random;
    private final double heatMultiplier;
    private final double doorCloseChance;

    private double temperature = 0;
    private boolean doorOpen = true;
    private boolean blackout = false;
    private long blackoutDeathAt;

    PowerRoom(int nightLevel, RandomGenerator random) {
        this.random = random;
        int extraNights = Math.max(0, Math.min(nightLevel, GameState.MAX_DIFFICULTY) - LAST_EASY_NIGHT);
        this.heatMultiplier = 1 + extraNights * HEAT_PER_EXTRA_NIGHT;
        this.doorCloseChance = DOOR_CLOSE_CHANCE + extraNights * DOOR_CLOSE_CHANCE_PER_EXTRA_NIGHT;
    }

    void tick(GameState game) {
        if (blackout) {
            if (game.now() >= blackoutDeathAt) game.jumpscare(Oneeyed.NAME);
            return;
        }
        if (doorOpen && game.now() % DOOR_CHECK_MILLIS == 0 && random.nextDouble() < doorCloseChance) {
            doorOpen = false;
        }
        temperature = Math.max(0, temperature + heatDelta(game));
        if (temperature >= MAX_TEMPERATURE) {
            temperature = MAX_TEMPERATURE;
            blackout = true;
            blackoutDeathAt = game.now() + DARKNESS_MILLIS
                    + random.nextInt(MIN_SURVIVAL_MILLIS, MAX_SURVIVAL_MILLIS + 1);
        }
    }

    private double heatDelta(GameState game) {
        double heating = 0;
        if (game.isWindowClosed()) heating += WINDOW_HEAT;
        if (!doorOpen) heating += SERVER_DOOR_HEAT;
        if (game.isLeftDoorClosed()) heating += DOOR_HEAT;
        if (game.isRightDoorClosed()) heating += DOOR_HEAT;

        if (!game.getCurrentCamera().isEmpty()) {
            // Le moniteur empêche de refroidir ; il ne chauffe que si une issue est fermée.
            if (heating == 0) return 0;
            heating += CAMERA_HEAT;
        }
        double delta = heating - PASSIVE_COOLING;
        return delta > 0 ? delta * heatMultiplier : delta;
    }

    void openDoor() { doorOpen = true; }

    public double getTemperature() { return temperature; }
    public boolean isDoorOpen() { return doorOpen; }
    public boolean isBlackout() { return blackout; }
}
