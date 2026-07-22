package com.xaadir.attendance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final Duration expiration;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes:120}") long expirationMinutes) {
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(secret);
        } catch (Exception ex) {
            throw new IllegalStateException("XAADIR_JWT_SECRET must be a valid Base64 value", ex);
        }
        if (bytes.length < 32) throw new IllegalStateException("XAADIR_JWT_SECRET must decode to at least 32 bytes");
        this.signingKey = Keys.hmacShaKeyFor(bytes);
        this.expiration = Duration.ofMinutes(expirationMinutes);
    }

    public String generateToken(UserPrincipal principal) {
        Instant now = Instant.now();
        return Jwts.builder()
            .claims(Map.of(
                "uid", principal.id(),
                "roles", principal.authorities().stream().map(Object::toString).toList()
            ))
            .subject(principal.username())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(expiration)))
            .signWith(signingKey)
            .compact();
    }

    public String extractUsername(String token) { return extractClaim(token, Claims::getSubject); }
    public boolean isValid(String token, UserPrincipal principal) {
        return principal.username().equalsIgnoreCase(extractUsername(token)) && !isExpired(token);
    }
    public long expiresInSeconds() { return expiration.toSeconds(); }

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
        return resolver.apply(claims);
    }
}
