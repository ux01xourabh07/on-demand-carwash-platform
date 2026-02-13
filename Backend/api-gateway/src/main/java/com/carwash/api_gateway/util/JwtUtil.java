package com.carwash.api_gateway.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
public class JwtUtil {

    private final String secret = "56464S8986R634558DS5AS5D5D7S67D4S7D67ASD6747S4D67DSF"; // 256-bit secret key for HS256 algorithm
    private Key key;

    @PostConstruct
    public void init() {
        // Initialize the secret key for JWT signature verification
        key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public boolean validateToken(String token) {
        try {
            // Using the parserBuilder() method
            Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception ex) {
            ex.printStackTrace(); // Optional: log this exception
            return false;
        }
    }

    public String getRoleFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("Role", String.class);
    }

    public String getUsernameFromToken(String token) {
        // Extract claims and get the username (subject)
        Claims claims = Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();  // Username is typically stored in the subject field
    }
}
