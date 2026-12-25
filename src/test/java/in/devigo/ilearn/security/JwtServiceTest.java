package in.devigo.ilearn.security;

import in.devigo.ilearn.config.JwtConfig;
import in.devigo.ilearn.config.JwtProperties;
import in.devigo.ilearn.entity.User;
import in.devigo.ilearn.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {
    private JwtService jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp(){
        var keyBytes = new byte[32];

        new SecureRandom().nextBytes(keyBytes);

        var properties = new JwtProperties(
                Base64.getEncoder()
                        .encodeToString(keyBytes),
                "iLearn",
                "iLearn-api",
                Duration.ofMinutes(15)
        );

        var config = new JwtConfig();

        var secretKey = config.secretKey(properties);

        var encoder =
                config.jwtEncoder(secretKey);

        var decoder =
                config.jwtDecoder(secretKey, properties);

        jwtService =
                new JwtService(encoder, properties);

        jwtDecoder = decoder;
    }

    @Test
    void shouldGenerateValidToken(){
        var user = User.builder()
                .id(1L)
                .role(Role.TEACHER)
                .build();

        var token = jwtService.generateToken(user);

        var jwt = jwtDecoder.decode(token);

        assertEquals("1", jwt.getSubject());

        assertEquals("TEACHER", jwt.getClaimAsString("role"));

        assertEquals(
                "iLearn",
                jwt.getClaimAsString("iss")
        );

        assertTrue(
                jwt.getAudience()
                        .contains("iLearn-api")
        );

        assertEquals(
                Duration.ofMinutes(15),
                Duration.between(
                        jwt.getIssuedAt(),
                        jwt.getExpiresAt()
                )
        );
    }

    @Test
    void shouldRejectTamperedToken(){
        var user = User.builder()
                .id(42L)
                .role(Role.STUDENT)
                .build();

        var token = jwtService.generateToken(user);

        var parts = token.split("\\.");

        var payload = new String(
                Base64.getUrlDecoder()
                        .decode(parts[1]),
                StandardCharsets.UTF_8
        );

        var modifiedPayload = payload.replace(
                "STUDENT",
                "TEACHER"
        );

        var encodedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        modifiedPayload.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        var tamperedToken = parts[0]
                + "." + encodedPayload
                + "." + parts[2];

        assertNotEquals(token, tamperedToken);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(tamperedToken)
        );
    }
}
