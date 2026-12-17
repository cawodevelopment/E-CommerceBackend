package com.io.github.cawodevelopment.user_service.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

import java.time.Duration;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        Resource privateKeyLocation,
        Resource publicKeyLocation,
        Duration accessTokenTtl,
        String issuer
) {
    public JwtProperties {
        if (accessTokenTtl == null) {
            accessTokenTtl = Duration.ofMinutes(60);
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "user-service";
        }
    }
}
