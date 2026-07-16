package org.ayken.springbackend.features.auth.infrastructure.Jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Email;
import org.ayken.springbackend.features.auth.models.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;

@Component
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMillis
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }

    public JwtToken generate(UserEntity user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(expirationMillis);

        String raw = Jwts.builder()
                .subject(user.getEmail())
                .claim("id", user.getId())
                .claim("name", user.getName())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();

        return new JwtToken(raw, expiresAt);
    }

    public Optional<Email> extractEmail(String raw) {
        try {
            // Note: verification with signingKey implicitly validates the 'exp' (expiration) claim.
            // If the token has expired, parseSignedClaims throws ExpiredJwtException.
            String subject = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(raw)
                    .getPayload()
                    .getSubject();
            return Optional.of(new Email(subject));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }


    public Optional<AuthenticatedUser> extractAuthenticatedUser(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Email email = new Email(claims.getSubject());
            Long id = claims.get("id", Long.class);
            String name = claims.get("name", String.class);
            Role role = Role.valueOf(claims.get("role", String.class));

            return Optional.of(new AuthenticatedUser(id, email, name, role));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
