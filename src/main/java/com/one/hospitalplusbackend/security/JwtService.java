package com.one.hospitalplusbackend.security;

import com.one.hospitalplusbackend.enums.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-token-expiration-ms}")
    private Long accessTokenExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String id, String name, String email, UserRole role) {

        LocalDateTime now = LocalDateTime.now();

        return Jwts.builder()
                .subject(email)
                .claim("id", id)
                .claim("name", name)
                .claim("email", email)
                .claim("role", role.name())
                .claim("date", now.toLocalDate().toString())
                .claim("time", now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    public String extractId(String token) {
        return getClaims(token).get("id", String.class);
    }

    public String extractName(String token) {
        return getClaims(token).get("name", String.class);
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    public String extractDate(String token) {
        return getClaims(token).get("date", String.class);
    }

    public String extractTime(String token) {
        return getClaims(token).get("time", String.class);
    }

    public boolean isValid(String token) {
        return getClaims(token).getExpiration().after(new Date());
    }

    public Date extractExpiration(String token) {
        return getClaims(token).getExpiration();
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}