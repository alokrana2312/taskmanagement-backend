
package com.taskmanagement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Service  // (to tell spring this is service class)
public class JwtService {

    private final SecretKey secretKey;
    private final long expiration;

    // constructor  (read configuration value from application.properties )
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration
    ){
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );
        this.expiration = expiration;
    }
    // Generate jwt token
    public String generateToken(String email){
        Date currentDate = new Date();

        Date expirationDate = new Date(
                currentDate.getTime() + expiration
        );
        return Jwts.builder()
                .subject(email)
                .issuedAt(currentDate)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
    }
    // Extract email from JWT token
    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();
    }

    // validate JWT token
    public boolean isTokenValid(String token, String email){

        String tokenEmail = extractEmail(token);
        return  tokenEmail.equals(email);
    }

    // Extract all claims from JWT token (read stored token information)
    private Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
