package fr.univ.fabron.fnaf_fabron.game;

import java.util.random.RandomGenerator;

/** Un monstre qui part du CROUS et entre par l'une des deux portes du bureau. */
abstract class DoorAnimatronic extends Animatronic {

    enum Door {
        LEFT("porte_gauche"), RIGHT("porte_droite");

        final String room;

        Door(String room) { this.room = room; }
    }

    private static final int MIN_ATTACK_MILLIS = 3_000;
    private static final int MAX_ATTACK_MILLIS = 9_000;
    private static final double CHAIR_NOISE_CHANCE = 0.25;

    private final Door door;
    private long attackDelay;

    /** @param rooms pièces traversées entre le CROUS et la porte */
    DoorAnimatronic(String name, int aiLevel, long moveIntervalMillis, RandomGenerator random, Door door, String... rooms) {
        super(name, aiLevel, moveIntervalMillis, random, pathOf(door, rooms));
        this.door = door;
    }

    private static String[] pathOf(Door door, String... rooms) {
        String[] path = new String[rooms.length + 2];
        path[0] = SPAWN;
        System.arraycopy(rooms, 0, path, 1, rooms.length);
        path[path.length - 1] = door.room;
        return path;
    }

    @Override
    protected boolean isBlocked(GameState game) {
        return door == Door.LEFT ? game.isLeftDoorClosed() : game.isRightDoorClosed();
    }

    @Override
    protected void onSiege() {
        attackDelay = random.nextInt(MIN_ATTACK_MILLIS, MAX_ATTACK_MILLIS + 1);
    }

    @Override
    protected long attackDelay(GameState game) { return attackDelay; }

    /** En se déplaçant dans le bâtiment, il lui arrive de bousculer une chaise. */
    @Override
    protected void onMoved(GameState game) {
        if (!getCurrentLocation().equals(door.room) && random.nextDouble() < CHAIR_NOISE_CHANCE) {
            game.triggerEvent("sfx_chair_scoot");
        }
    }
}
