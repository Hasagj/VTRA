package net.hasagj.backend.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import net.hasagj.backend.util.TokenType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(Long userId, String username) {
        return this.buildToken(userId, username, TokenType.ACCESS, accessExpirationMs);
    }

    public String generateRefreshToken(Long userId, String username) {
        return this.buildToken(userId, username, TokenType.REFRESH, refreshExpirationMs);
    }

    private String buildToken(Long userId, String username, TokenType type, long expirationTime) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("type", type.name())
                .issuedAt(now)
                .signWith(signingKey)
                .expiration(new Date(now.getTime() + expirationTime))
                .compact();
    }

    public Long extractUserId(String token) {
        return Long.parseLong(this.extractAllClaims(token).getSubject());
    }

    public boolean isTokenValid(String token, TokenType expectedType) {
        try {
            Claims claims = this.extractAllClaims(token);
            TokenType type = TokenType.valueOf(claims.get("type", String.class));
            return expectedType.equals(type) && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
