package com.lostandfound.network.service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
// import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    
    // INJECTS THE SECRET KEY FROM APPLICATION.PROPERTIES (BASE64  ENCODED)
    @Value("${jwt.secret-key}")
    private String secretKey;

    /*
     * decodes the Base64 key and prepares it for sigining / verification
     */

     private Key getSignInKey(){
        byte[] keyBytes = Decoders.BASE64.decode (secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
     }

     /*
      * Parses the JWT to extract all claims (payload data)
      */

      private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
            .setSigningKey(getSignInKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
      }

    /**
     * Extracts a specific claim from the token using a simple lambda.
     */
    public String extractUsername(String token) {
        // 1. Get all claims (payload) from the JWT
        Claims claims = extractAllClaims(token);
        
        // 2. Return the subject (username/email) from the claims
        return claims.getSubject();
    }

    private Date extractExpiration(String token) {
        // 1. Get all claims
        Claims claims = extractAllClaims(token);
        
        // 2. Return expiration date from claims
        return claims.getExpiration();
    }

    /**
     * Check if the token has expired
     */
    private boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration.before(new Date()); // true if token is expired
    }

       /**
     * Generates a JWT with no extra claims (simple version).
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

     /**
     * Generates a JWT with optional extra claims.
     * - Sets the subject = username
     * - Sets issue date and expiration (24 hrs)
     * - Signs with HS256 algorithm and our secret key
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // 24 hrs
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
}
