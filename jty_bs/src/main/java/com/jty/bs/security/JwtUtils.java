package com.jty.bs.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Utility — token generation, parsing, and validation.
 * Uses HMAC-SHA256 (HS256) via the jjwt library.
 */
@Component
public class JwtUtils {

    private final SecretKey secretKey;
    private final long expiration;

    /**
     * @param secret     signing secret from application.yml (min 32 chars for HS256)
     * @param expiration token TTL in milliseconds
     */
    public JwtUtils(@Value("${jwt.secret}") String secret,
                    @Value("${jwt.expiration}") long expiration) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /** Generate a JWT token containing userId and role */
    public String generateToken(Long userId, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Parse token and return claims; returns null if token is invalid/expired */
    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException | MalformedJwtException | SignatureException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Extract userId from token claims */
    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    /** Extract role from token claims */
    public String getRole(Claims claims) {
        return claims.get("role", String.class);
    }

    /** Check if token is valid (not expired, signature matches) */
    public boolean isTokenValid(String token) {
        return parseToken(token) != null;
    }
}
