package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/** Le plus rapide : toujours le premier à quitter le CROUS, il vise la porte droite. */
class Bluebear extends DoorAnimatronic {

    static final String NAME = "Bluebear";

    Bluebear(int aiLevel, RandomGenerator random) {
        super(NAME, aiLevel, 4_000, random, Door.RIGHT, "ext_02", "int_05", "int_03", "esc_01");
    }
}
