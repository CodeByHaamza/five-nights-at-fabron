package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/** Un hasard pipé, pour écrire des tests dont on connaît la fin. */
record LoadedDice(boolean monstersMove, boolean serverDoorCloses) implements RandomGenerator {

    static final LoadedDice CALM = new LoadedDice(false, false);
    static final LoadedDice HUNGRY = new LoadedDice(true, false);

    @Override public int nextInt(int bound) { return monstersMove ? 0 : bound - 1; }
    @Override public int nextInt(int origin, int bound) { return origin; }
    @Override public double nextDouble() { return serverDoorCloses ? 0 : 0.999; }
    @Override public long nextLong() { return 0; }
}
