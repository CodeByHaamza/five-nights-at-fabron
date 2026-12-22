package fr.univ.fabron.fnaf_fabron.game;

/**
 * Ce que le joueur est en train de faire. Un champ absent laisse l'état précédent en place.
 *
 * @param currentCamera  caméra regardée, ou chaîne vide si le moniteur est rangé
 * @param openServerDoor {@code true} pour rouvrir la porte de la salle des serveurs
 */
public record PlayerActions(
        Boolean leftDoorClosed,
        Boolean rightDoorClosed,
        Boolean windowClosed,
        String currentCamera,
        Boolean openServerDoor) {
}
