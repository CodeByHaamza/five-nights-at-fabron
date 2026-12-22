package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/** Sort du CROUS après Bluebear et contourne le bâtiment jusqu'à la porte gauche. */
class Redbear extends DoorAnimatronic {

    static final String NAME = "Redbear";

    Redbear(int aiLevel, RandomGenerator random) {
        super(NAME, aiLevel, 5_000, random, Door.LEFT, "ext_02", "int_05", "esc_03", "esc_02", "int_02");
    }

    @Override
    protected boolean canLeave(GameState game) {
        return !isAtSpawn() || !game.isAt(Bluebear.NAME, SPAWN);
    }
}
