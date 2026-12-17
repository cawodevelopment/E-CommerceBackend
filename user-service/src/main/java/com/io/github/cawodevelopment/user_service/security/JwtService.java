package com.io.github.cawodevelopment.user_service.security;

import com.io.github.cawodevelopment.user_service.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Instant;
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

    public String generateToken(User user) {
        if (user.getId() == null) {
            throw new IllegalArgumentException("User id must not be null");
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.accessTokenTtl());

        return Jwts.builder()
                .issuer(jwtProperties.issuer())
                .subject(String.valueOf(user.getId()))
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(jwtKeyService.getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtKeyService.getPublicKey())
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

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = extractAllClaims(token);
            String subject = claims.getSubject();
            Date expiration = claims.getExpiration();
            String expectedSubject;
            if (userDetails instanceof CustomUserDetails customUserDetails) {
                Long id = customUserDetails.getUser().getId();
                if (id == null) {
                    return false;
                }
                expectedSubject = String.valueOf(id);
            } else {
                expectedSubject = userDetails.getUsername();
            }
            return subject != null
                    && subject.equals(expectedSubject)
                    && (expiration == null || expiration.after(new Date()));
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
