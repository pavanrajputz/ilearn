package in.devigo.ilearn.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

    @Bean
    public SecretKey secretKey(
            JwtProperties properties
    ){
        var keyBytes = Base64.getDecoder()
                .decode(properties.secret());

        if(keyBytes.length<32){
            throw new IllegalArgumentException(
                    "Jwt Secret must contain at least 32 bytes"
            );
        }

        if(properties.expiration().isNegative() ||
        properties.expiration().isZero()){
            throw new IllegalArgumentException(
                    "Jwt expiration must be positive"
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey jwtSecretKey
    ){
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecretKey)
        );
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            JwtProperties properties
    ){
        var decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        var issuerValidator = JwtValidators
                .createDefaultWithIssuer(
                        properties.issuer()
                );

        OAuth2TokenValidator<Jwt> audienceValidator =
                jwt -> {
                        var audiences = jwt.getAudience();

                        if(audiences!=null &&
                        audiences.contains(properties.audience())){
                            return OAuth2TokenValidatorResult.success();
                        }

                        return OAuth2TokenValidatorResult.failure(
                                new OAuth2Error(
                                        "invalid_token",
                                        "Invalid token audience",
                                        null
                                )
                        );
                };

        OAuth2TokenValidator<Jwt> requiredClaimsValidator =
                jwt -> {

                    if(jwt.getExpiresAt() != null &&
                    jwt.getSubject() != null &&
                    !jwt.getSubject().isBlank()){
                        return OAuth2TokenValidatorResult.success();
                    }

                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error(
                                    "invalid_token",
                                    "Required claims are missing",
                                    null
                            )
                    );
                };
        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator,
                        requiredClaimsValidator
                )
        );
        return decoder;
    }
}
