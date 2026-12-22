package fr.univ.fabron.fnaf_fabron.auth;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.univ.fabron.fnaf_fabron.player.Player;

/** Comptes autorisés à utiliser les outils de développement. Aucun par défaut. */
@Component
public class DevPlayers {

    private final Set<String> usernames;

    public DevPlayers(@Value("${game.dev-players:}") Set<String> usernames) {
        this.usernames = Set.copyOf(usernames);
    }

    public boolean contains(Player player) {
        return usernames.contains(player.getUsername());
    }
}
