package com.example.expensetracker.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    private final String SECRET = "replace_this_with_a_long_random_secret";
    private final long EXPIRATION_MS = 1000L * 60 * 60 * 24;
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + EXPIRATION_MS);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }
    public String extractUsername(String token) { return extractAllClaims(token).getSubject(); }
    private Claims extractAllClaims(String token) { return Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody(); }
    private boolean isTokenExpired(String token) { return extractAllClaims(token).getExpiration().before(new Date()); }
    public Boolean validateToken(String token, String username) { final String extracted = extractUsername(token); return (extracted.equals(username) && !isTokenExpired(token)); }
}
