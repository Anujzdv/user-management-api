package com.example.usermanagement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JwtTokenProvider - Handles JWT Token generation and validation
 * 
 * JWT = JSON Web Token
 * A token that proves the user is authenticated without storing session data on server
 * 
 * @Component: Marks this as a Spring component (singleton bean)
 *            Available for dependency injection (@Autowired)
 */
@Component
public class JwtTokenProvider {

    /**
     * Secret key - Used to sign the token
     * 
     * @Value: Reads from application.properties
     * jwt.secret.key=mySecretKeyForJWTTokenGenerationPleaseChangeInProduction12345
     * 
     * IMPORTANT: In production, use a strong random value!
     * Example: Use: java -cp spring-security-crypto-*.jar org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
     * Or generate online: https://www.allkeysgenerator.com/
     */
    @Value("${jwt.secret.key}")
    private String secretKey;

    /**
     * Token expiration time (in milliseconds)
     * 
     * @Value: Reads from application.properties
     * jwt.expiration.ms=86400000
     * 
     * 86400000 ms = 24 hours
     * After 24 hours, token expires and user must login again
     */
    @Value("${jwt.expiration.ms}")
    private long expirationTime;

    /**
     * Get the signing key as SecretKey object
     * 
     * Why? JJWT library requires SecretKey for signing/verifying
     * We create it from the string secret key
     * 
     * @return SecretKey object for JWT operations
     */
    private SecretKey getSigningKey() {
        // Keys.hmacShaKeyFor() creates a secure key from our secret
        // HS256 (HMAC with SHA-256) is a common algorithm
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    /**
     * GENERATE JWT TOKEN
     * 
     * Called after user successfully logs in
     * 
     * What we put in the token (claims):
     * - Subject (sub): User's email
     * - Issued At (iat): When token was created
     * - Expiry (exp): When token expires
     * 
     * Example Usage:
     * String token = jwtTokenProvider.generateToken("john@example.com");
     * 
     * @param userEmail The user's email (what identifies them)
     * @return JWT token string
     */
    public String generateToken(String userEmail) {
        // Current time
        Date now = new Date();
        
        // Calculate expiry time (now + 24 hours)
        Date expiryDate = new Date(now.getTime() + expirationTime);

        // Build the token
        return Jwts.builder()
                // Subject: User identifier (email)
                .setSubject(userEmail)
                
                // Issued At: When token was created
                .setIssuedAt(now)
                
                // Expiry: When token becomes invalid
                .setExpiration(expiryDate)
                
                // Sign: Use our secret key and HS256 algorithm
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                
                // Compact: Convert to string format
                .compact();

        // Example output:
        // eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiaWF0IjoxNjc1MzUwMDAwLCJleHAiOjE2NzUzNjE4MDB9.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
    }

    /**
     * VALIDATE JWT TOKEN
     * 
     * Called on every protected request to verify token is valid
     * 
     * Checks:
     * ✓ Token structure is correct
     * ✓ Signature matches (not tampered with)
     * ✓ Token is not expired
     * 
     * Example Usage:
     * if (jwtTokenProvider.validateToken(token)) {
     *     // Token is valid, allow request
     * } else {
     *     // Token is invalid, return 401 Unauthorized
     * }
     * 
     * @param token The JWT token to validate
     * @return true if valid, false if invalid/expired
     */
    public boolean validateToken(String token) {
        try {
            // Parse and verify the token
            Jwts.parser()
                    .verifyWith(getSigningKey())  // Use same secret key to verify signature
                    .build()
                    .parseSignedClaims(token);          // Parse the token
            
            return true;  // Token is valid
            
        } catch (SecurityException e) {
            // Signature verification failed
            System.err.println("Invalid JWT signature: " + e.getMessage());
            return false;
            
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            // Token format is wrong
            System.err.println("Invalid JWT token: " + e.getMessage());
            return false;
            
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // Token has expired
            System.err.println("JWT token is expired: " + e.getMessage());
            return false;
            
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            // Token uses unsupported algorithm
            System.err.println("JWT token is unsupported: " + e.getMessage());
            return false;
            
        } catch (IllegalArgumentException e) {
            // Token is empty or null
            System.err.println("JWT claims string is empty: " + e.getMessage());
            return false;
        }
    }

    /**
     * EXTRACT EMAIL FROM TOKEN
     * 
     * After validating token, extract the user's email
     * 
     * The "Subject" (sub) claim contains the email
     * 
     * Example Usage:
     * String email = jwtTokenProvider.getEmailFromToken(validToken);
     * // email = "john@example.com"
     * 
     * @param token Valid JWT token
     * @return User's email from the token
     */
    public String getEmailFromToken(String token) {
        try {
            // Parse the token (without verifying, since we already validated)
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // Extract and return the subject (email)
            return claims.getSubject();

        } catch (Exception e) {
            System.err.println("Error extracting email from token: " + e.getMessage());
            return null;
        }
    }

    /**
     * GET EXPIRATION TIME FROM TOKEN
     * 
     * Extract when the token expires
     * Useful for debugging or showing to user
     * 
     * @param token Valid JWT token
     * @return Date when token expires
     */
    public Date getExpirationDateFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims.getExpiration();

        } catch (Exception e) {
            System.err.println("Error extracting expiration date: " + e.getMessage());
            return null;
        }
    }

    /**
     * CHECK IF TOKEN IS EXPIRED
     * 
     * Utility method to check expiration
     * 
     * @param token JWT token
     * @return true if expired, false if still valid
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expirationDate = getExpirationDateFromToken(token);
            return expirationDate != null && expirationDate.before(new Date());

        } catch (Exception e) {
            return true;  // If any error, consider it expired
        }
    }
}
