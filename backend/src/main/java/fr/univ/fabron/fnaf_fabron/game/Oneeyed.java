package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/**
 * Actif à partir de la nuit 3, dernier à quitter le CROUS. Il s'attarde près de la boîte à musique
 * (int_04) avant de viser la porte droite. C'est aussi lui qui surgit pendant une coupure de courant.
 */
class Oneeyed extends DoorAnimatronic {

    static final String NAME = "Oneeyed";
    private static final int FIRST_NIGHT = 3;
    private static final String[] ROOMS = {"ext_02", "int_05", "int_04", "int_03", "esc_01"};
    private static final int MUSIC_BOX_STEP = 3;

    Oneeyed(int aiLevel, RandomGenerator random) {
        super(NAME, aiLevel < FIRST_NIGHT ? 0 : aiLevel, 6_000, random, Door.RIGHT, ROOMS);
    }

    @Override
    protected boolean canLeave(GameState game) {
        return !isAtSpawn() || !(game.isAt(Bluebear.NAME, SPAWN) || game.isAt(Redbear.NAME, SPAWN));
    }

    /** Il ne rentre au CROUS que si Redbear y est ; sinon il se replie dans la première pièce libre. */
    @Override
    protected int retreatStep(GameState game) {
        if (game.isAt(Redbear.NAME, SPAWN)) return 0;
        for (int step = 1; step < MUSIC_BOX_STEP; step++) {
            if (game.occupantOf(ROOMS[step - 1], this) == null) return step;
        }
        return MUSIC_BOX_STEP;
    }
}
