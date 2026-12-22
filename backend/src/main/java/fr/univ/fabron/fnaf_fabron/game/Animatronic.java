package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/**
 * Un monstre qui progresse pas à pas sur son itinéraire.
 *
 * <p>À intervalle régulier, il lance un dé à 20 faces : s'il fait au plus son niveau d'agressivité
 * (la nuit en cours, plafonnée à 10), il avance d'une pièce.
 */
public abstract class Animatronic {

    /** Le CROUS, point de départ partagé de l'équipe. */
    static final String SPAWN = "ext_03";
    static final String OFFICE = "office";

    /** Durée pendant laquelle une issue doit rester fermée pour décourager un monstre. */
    protected static final long GIVE_UP_MILLIS = 3_000;
    private static final int DICE_FACES = 20;

    protected final RandomGenerator random;
    private final String name;
    private final int aiLevel;
    private final long moveIntervalMillis;
    private final String[] path;

    private int step = 0;
    private boolean inOffice = false;
    private long lastMoveAt = 0;
    private long arrivedAt = 0;
    /** Instant où le monstre s'est heurté à une issue fermée, ou -1. */
    private long blockedSince = -1;

    protected Animatronic(String name, int aiLevel, long moveIntervalMillis, RandomGenerator random, String... path) {
        this.name = name;
        this.aiLevel = aiLevel;
        this.moveIntervalMillis = moveIntervalMillis;
        this.random = random;
        this.path = path;
    }

    /** Vit une seconde de la nuit. */
    final void tick(GameState game) {
        if (aiLevel <= 0) return;
        if (isAtLastStep()) {
            siege(game);
        } else if (canLeave(game) && game.now() - lastMoveAt >= moveIntervalMillis) {
            lastMoveAt = game.now();
            if (random.nextInt(DICE_FACES) < aiLevel && advance(game)) onMoved(game);
        }
    }

    /** Devant l'issue : elle est fermée et le monstre se lasse, ou elle est ouverte et il finit par entrer. */
    private void siege(GameState game) {
        if (isBlocked(game)) {
            if (blockedSince < 0) {
                blockedSince = game.now();
                onBlocked(game);
            } else if (game.now() - blockedSince >= GIVE_UP_MILLIS) {
                goTo(retreatStep(game), game);
            }
            return;
        }
        blockedSince = -1;
        if (game.now() - arrivedAt >= attackDelay(game)) attack(game);
    }

    void attack(GameState game) {
        inOffice = true;
        game.jumpscare(name);
    }

    /**
     * Avance d'une pièce. Si elle est occupée, son occupant est poussé vers la suivante ; s'il est
     * coincé devant une issue, personne ne bouge.
     */
    final boolean advance(GameState game) {
        if (isAtLastStep()) return false;
        Animatronic occupant = game.occupantOf(path[step + 1], this);
        if (occupant != null && !occupant.advance(game)) return false;
        goTo(step + 1, game);
        return true;
    }

    final boolean stepBack(GameState game) {
        if (step == 0) return false;
        goTo(step - 1, game);
        return true;
    }

    private void goTo(int newStep, GameState game) {
        step = newStep;
        lastMoveAt = game.now();
        arrivedAt = game.now();
        blockedSince = -1;
        if (isAtLastStep()) onSiege();
    }

    private boolean isAtLastStep() { return step == path.length - 1; }

    /** L'issue visée est-elle fermée ? */
    protected abstract boolean isBlocked(GameState game);

    /** Temps passé devant une issue ouverte avant d'attaquer. */
    protected abstract long attackDelay(GameState game);

    /** Étape à laquelle le monstre repart après avoir trouvé porte close. */
    protected int retreatStep(GameState game) { return 0; }

    protected boolean canLeave(GameState game) { return true; }

    protected void onMoved(GameState game) { }

    protected void onBlocked(GameState game) { }

    protected void onSiege() { }

    protected final boolean isAtSpawn() { return step == 0; }

    protected final void waitHere(GameState game) { lastMoveAt = game.now(); }

    public String getCurrentLocation() { return inOffice ? OFFICE : path[step]; }
    public String getName() { return name; }
}
