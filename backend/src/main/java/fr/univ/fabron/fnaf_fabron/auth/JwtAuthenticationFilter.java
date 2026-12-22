package fr.univ.fabron.fnaf_fabron.auth;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;

import fr.univ.fabron.fnaf_fabron.player.Player;
import fr.univ.fabron.fnaf_fabron.player.PlayerRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Reconnaît le joueur à partir de l'en-tête {@code Authorization: Bearer <jeton>}. */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final PlayerRepository players;
    private final DevPlayers devPlayers;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, PlayerRepository players, DevPlayers devPlayers) {
        this.jwtUtil = jwtUtil;
        this.players = players;
        this.devPlayers = devPlayers;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) authenticate(header.substring(PREFIX.length()));
        chain.doFilter(request, response);
    }

    private void authenticate(String token) {
        String username;
        try {
            username = jwtUtil.getUsername(token);
        } catch (JWTVerificationException invalid) {
            return; // Jeton invalide ou expiré : la requête reste anonyme.
        }
        players.findByUsername(username).ifPresent(this::login);
    }

    private void login(Player player) {
        var authorities = devPlayers.contains(player)
                ? AuthorityUtils.createAuthorityList("ROLE_PLAYER", "ROLE_DEV")
                : AuthorityUtils.createAuthorityList("ROLE_PLAYER");
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(player, null, authorities));
    }
}
