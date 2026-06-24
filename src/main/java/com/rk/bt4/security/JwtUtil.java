package com.rk.bt4.security;

import com.rk.bt4.model.Student;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final Key key;
    private final long accessTokenMillis;
    private final long refreshTokenMillis;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.access-token-expiration-minutes}") long accessMinutes,
                   @Value("${jwt.refresh-token-expiration-days}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessTokenMillis = accessMinutes * 60 * 1000;
        this.refreshTokenMillis = refreshDays * 24 * 60 * 60 * 1000;
    }

    public String generateAccessToken(Student student, String refreshToken) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(String.valueOf(student.getId()))
                .claim("email", student.getEmail())
                .claim("refreshToken", refreshToken)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + accessTokenMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(Student student) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(String.valueOf(student.getId()))
                .claim("email", student.getEmail())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + refreshTokenMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseClaims(String token) throws JwtException {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}

