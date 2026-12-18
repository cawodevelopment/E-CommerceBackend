package com.io.github.cawodevelopment.inventory_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    private final JwtKeyService jwtKeyService;
    private final JwtProperties jwtProperties;

    public JwtService(JwtKeyService jwtKeyService, JwtProperties jwtProperties) {
        this.jwtKeyService = jwtKeyService;
        this.jwtProperties = jwtProperties;
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtKeyService.getPublicKey())
                .requireIssuer(jwtProperties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        return claimsResolver.apply(extractAllClaims(token));
    }

    public String extractSubject(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Long extractUserId(String token) {
        return extractClaim(token, claims -> {
            String subject = claims.getSubject();
            if (subject == null) {
                return null;
            }
            try {
                return Long.parseLong(subject);
            } catch (NumberFormatException ex) {
                return null;
            }
        });
    }

    public String extractEmail(String token) {
        return extractClaim(token, claims -> claims.get("email", String.class));
    }

    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public boolean isTokenValid(String token, CustomUserDetails userDetails) {
        try {
            Claims claims = extractAllClaims(token);
            return String.valueOf(userDetails.getUserId()).equals(claims.getSubject())
                    && userDetails.getUsername().equals(claims.get("email", String.class))
                    && userDetails.getRole().equals(claims.get("role", String.class));
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            Date expiration = claims.getExpiration();
            return expiration == null || expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
