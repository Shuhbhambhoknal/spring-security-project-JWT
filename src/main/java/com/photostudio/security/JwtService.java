package com.photostudio.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

//Tells Spring Boot that JwtService is a service class.
//Spring automatically creates and manages its object.
//Other classes can inject and use JwtService.

@Service
public class JwtService {

    //    Reads the JWT secret from application.properties.
//    Used to sign and verify JWT tokens.
//    Prevents attackers from modifying tokens without detection
    @Value("${jwt.secret}")
    private String secretKey;


    //    Reads the JWT expiration duration.
//    Default value is 3600000 milliseconds.
//    This equals 1 hour.
    @Value("${jwt.expiration-ms:3600000}")
    private long jwtExpirationMs;

    /*  Generates a JWT token using the username and role.generateToken() receives the username and role,
      stores the role as a JWT claim, and calls buildToken() to create the token.*/
    public String generateToken(String username, String role) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", role);
        return buildToken(extraClaims, username, jwtExpirationMs);
    }

    //buildToken() creates a JWT containing the username, role, creation time, and expiration time, signs it using HS256, and returns the token string.
    private String buildToken(Map<String, Object> extraClaims, String subject, long expiration) {
        return Jwts.builder().claims(extraClaims).subject(subject).issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(),
                        Jwts.SIG.HS256).compact();
    }

    //validateToken() verifies the JWT signature and expiration, returning true for a valid token and false for an invalid or expired token
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    //extractUsername() extracts the username stored in the JWT subject (sub) claim
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    //extractRole() extracts the user's role from the JWT claims
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    //getExpirationTime() returns the configured JWT expiration duration in milliseconds, not the exact expiration timestamp
    public long getExpirationTime() {
        return jwtExpirationMs;
    }

    //isTokenExpired() compares the JWT expiration time with the current time and returns whether the token has expired.
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    //extractClaim() verifies and reads the JWT payload, then extracts the requested information using a generic function.
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload();
        return claimsResolver.apply(claims);
    }

    //getSignInKey() converts the Base64-encoded secret into a secure HMAC key used to sign and verify JWT tokens
    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

