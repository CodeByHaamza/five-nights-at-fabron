package fr.univ.fabron.fnaf_fabron.auth;

import com.auth0.jwt.exceptions.JWTVerificationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil("test-secret-key-2026");
    }

    @Test
    @DisplayName("Doit générer un token valide qui contient le bon nom d'utilisateur")
    void shouldGenerateAndReadToken() {
        String username = "Hamza";
        String token = jwtUtil.generateToken(username);

        assertNotNull(token, "Le token ne doit pas être nul");
        assertEquals(username, jwtUtil.getUsername(token));
    }

    @Test
    @DisplayName("Doit rejeter un token signé avec un autre secret")
    void shouldRejectTamperedOrForeignToken() {
        JwtUtil otherUtil = new JwtUtil("other-secret-key");
        String foreignToken = otherUtil.generateToken("Hamza");

        assertThrows(JWTVerificationException.class, () -> jwtUtil.getUsername(foreignToken));
    }
}
