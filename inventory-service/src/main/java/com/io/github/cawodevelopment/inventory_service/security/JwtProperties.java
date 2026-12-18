package com.io.github.cawodevelopment.inventory_service.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        Resource publicKeyLocation,
        String issuer
) {
    public JwtProperties {
        if (issuer == null || issuer.isBlank()) {
            issuer = "user-service";
        }
    }
}
