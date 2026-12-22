package fr.univ.fabron.fnaf_fabron.auth;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

/** Crée et vérifie les jetons JWT des joueurs. */
@Component
public class JwtUtil {

    private static final Logger LOG = LoggerFactory.getLogger(JwtUtil.class);
    private static final Duration VALIDITY = Duration.ofDays(1);

    /** Secrets d'exemple publiés dans le dépôt : n'importe qui pourrait signer des jetons avec. */
    private static final Set<String> PUBLISHED_SECRETS = Set.of(
            "dev-only-fnaf-fabron-secret-change-in-prod",
            "change-this-secret-before-production");

    private final Algorithm algorithm;

    public JwtUtil(@Value("${jwt.secret:}") String secret) {
        this.algorithm = Algorithm.HMAC256(usableSecret(secret));
    }

    private static String usableSecret(String secret) {
        if (secret != null && !secret.isBlank() && !PUBLISHED_SECRETS.contains(secret)) return secret;
        LOG.warn("JWT_SECRET absent ou public : un secret aléatoire est utilisé, les joueurs devront se "
                + "reconnecter après chaque redémarrage.");
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public String generateToken(String username) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(username)
                .withIssuedAt(now)
                .withExpiresAt(now.plus(VALIDITY))
                .sign(algorithm);
    }

    public String getUsername(String token) {
        return JWT.require(algorithm).build().verify(token).getSubject();
    }
}
