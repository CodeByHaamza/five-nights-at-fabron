package fr.univ.fabron.fnaf_fabron.auth;

import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

/**
 * Composant utilitaire chargé de la création et de la validation des tokens JWT.
 */
@Component
public class JwtUtil {

    private static final String DEFAULT_DEV_SECRET = "dev-only-fnaf-fabron-secret-change-in-prod";
    private final Algorithm algorithm;

    public JwtUtil() {
        this(DEFAULT_DEV_SECRET);
    }

    @Autowired
    public JwtUtil(@Value("${jwt.secret:" + DEFAULT_DEV_SECRET + "}") String secret) {
        String effectiveSecret = (secret == null || secret.isBlank()) ? DEFAULT_DEV_SECRET : secret;
        this.algorithm = Algorithm.HMAC256(effectiveSecret);
    }

    public String generateToken(String username) {
        return JWT.create()
                .withSubject(username)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 86400000L))
                .sign(algorithm);
    }

    public String getUsername(String token) {
        return JWT.require(algorithm)
                .build()
                .verify(token)
                .getSubject();
    }
}
