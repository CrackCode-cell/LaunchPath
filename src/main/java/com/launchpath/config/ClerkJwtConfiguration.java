package com.launchpath.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.util.Assert;

@Configuration
public class ClerkJwtConfiguration {

    @Bean
    @ConditionalOnProperty(
            prefix = "app.security.clerk",
            name = "enabled",
            havingValue = "true"
    )
    public JwtDecoder clerkJwtDecoder(
            @Value("${app.security.clerk.issuer}") String issuer,
            @Value("${app.security.clerk.jwk-set-uri}") String jwkSetUri) {

        Assert.hasText(issuer, "Clerk issuer must be configured.");
        Assert.hasText(jwkSetUri, "Clerk JWKS URL must be configured.");

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(jwkSetUri)
                .build();

        OAuth2TokenValidator<Jwt> validator =
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(issuer)
                );

        decoder.setJwtValidator(validator);

        return decoder;
    }
}
