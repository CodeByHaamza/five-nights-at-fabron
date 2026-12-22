package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/**
 * Actif à partir de la nuit 2, il escalade la façade jusqu'à la fenêtre. L'observer sur la caméra
 * EXT 1 le fige pendant la montée, mais le provoque une fois qu'il est arrivé.
 */
class Burncap extends Animatronic {

    static final String NAME = "Burncap";
    private static final int FIRST_NIGHT = 2;
    private static final String CAMERA = "ext_01";
    private static final long WATCHED_ATTACK_MILLIS = 4_000;
    private static final long UNWATCHED_ATTACK_MILLIS = 10_000;

    Burncap(int aiLevel, RandomGenerator random) {
        super(NAME, aiLevel < FIRST_NIGHT ? 0 : aiLevel, 10_000 - aiLevel * 400L, random,
                "ext_01_0", "ext_01_1", "ext_01_2", "ext_01_3");
    }

    private boolean isWatched(GameState game) { return CAMERA.equals(game.getCurrentCamera()); }

    @Override
    protected boolean canLeave(GameState game) {
        if (!isWatched(game)) return true;
        waitHere(game);
        return false;
    }

    @Override
    protected boolean isBlocked(GameState game) { return game.isWindowClosed(); }

    @Override
    protected void onBlocked(GameState game) { game.triggerEvent("sfx_window_knock"); }

    @Override
    protected long attackDelay(GameState game) {
        return isWatched(game) ? WATCHED_ATTACK_MILLIS : UNWATCHED_ATTACK_MILLIS;
    }

    /** Il redescend d'un étage seulement : il reste accroché à la façade. */
    @Override
    protected int retreatStep(GameState game) { return 1; }
}
