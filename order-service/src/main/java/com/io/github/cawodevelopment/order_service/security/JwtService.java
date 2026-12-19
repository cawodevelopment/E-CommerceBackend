package com.io.github.cawodevelopment.order_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final JwtKeyService keyService;
    private final JwtProperties properties;

    public JwtService(JwtKeyService keyService, JwtProperties properties) {
        this.keyService = keyService;
        this.properties = properties;
    }

    public CustomUserDetails authenticate(String token) {
        Claims claims = Jwts.parser().verifyWith(keyService.getPublicKey()).requireIssuer(properties.issuer())
                .build().parseSignedClaims(token).getPayload();
        Long userId = Long.valueOf(claims.getSubject());
        String email = claims.get("email", String.class);
        String role = claims.get("role", String.class);
        if (email == null || role == null || !(role.equals("USER") || role.equals("ADMIN"))) {
            throw new IllegalArgumentException("Invalid JWT claims");
        }
        return new CustomUserDetails(userId, email, role);
    }
}
