package banco.base.test.infrastructure.adapter.in.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "ZmFrZS1zZWNyZXQta2V5LWZvci1kZXYtZW52aXJvbm1lbnQtdGhpcy1tdXN0LWJlLWxvbmc=");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);
    }

    @Test
    void generatesAndValidatesToken() {
        String token = jwtService.generateToken("admin", "ADMIN");

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
        assertThat(jwtService.extractRole(token)).isEqualTo("ADMIN");
        assertThat(jwtService.isTokenValid(token, "admin")).isTrue();
    }

    @Test
    void rejectsInvalidTokenClaims() {
        assertThat(jwtService.parseClaims("invalid.token.value")).isEmpty();
    }
}
