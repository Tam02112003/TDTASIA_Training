package unit.tdtasia.demo.utils.auth;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import io.github.cdimascio.dotenv.Dotenv;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret:}")
    private String jwtSecretProperty;

    @Value("${jwt.expiration-ms:3600000}")
    private long jwtExpirationMs;
    private Key signingKey;

    @PostConstruct
    public void init() {
        String secret = jwtSecretProperty;

        if (secret == null || secret.isBlank()) {
            secret = System.getenv("JWT_SECRET");
        }

        if (secret == null || secret.isBlank()) {
            try {
                Dotenv dotenv = Dotenv.load();
                String fromDotenv = dotenv.get("JWT_SECRET");
                if (fromDotenv != null && !fromDotenv.isBlank()) {
                    secret = fromDotenv;
                }
                // Try expiration from dotenv if property was default
                if ((jwtExpirationMs == 3600000) && dotenv.get("JWT_EXPIRATION_MS") != null) {
                    try {
                        jwtExpirationMs = Long.parseLong(dotenv.get("JWT_EXPIRATION_MS"));
                    } catch (NumberFormatException e) {
                        log.warn("Invalid JWT_EXPIRATION_MS in .env: {}", dotenv.get("JWT_EXPIRATION_MS"));
                    }
                }
            } catch (Exception e) {
                log.debug("No .env loaded or Dotenv not available: {}", e.getMessage());
            }
        }

        // JWT_SECRET to be provided for predictable behavior.
        if (secret == null || secret.isBlank()) {
            signingKey = null;
            log.error("JWT secret is missing. Set 'jwt.secret' in application.properties, the JWT_SECRET environment variable, or a .env file. The application will not be able to validate or generate tokens until this is provided.");
            return; // leave signingKey null
        }

        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            log.warn("JWT secret is shorter than recommended (>=32 bytes). This may be insecure.");
        }

        try {
            signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            signingKey = null;
            log.error("Failed to create signing key from provided secret: {}", e.getMessage());
        }

        // Safe logging: avoid NPE if secret is null
        if (secret != null) {
            log.info("Loaded JWT secret length: {}", secret.length());
            log.info("First 10 chars of secret: {}", secret.substring(0, Math.min(10, secret.length())));
        }
        if (signingKey != null) {
            log.info("SigningKey hashCode: {}", signingKey.hashCode());
        }
        log.info("JWT initialized. Using expiration (ms) = {}", jwtExpirationMs);
    }

    private void ensureSigningKey() {
        if (signingKey == null) {
            throw new IllegalStateException("JWT signing key is not initialized. Provide a persistent JWT secret via application.properties (jwt.secret) or environment variable JWT_SECRET.");
        }
    }

    /**
     * Create JWT from username
     */
    public String generateJwtToken(String username, UserDetails userDetails) {
        ensureSigningKey();

        var roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Log the signing key fingerprint to help diagnose signature mismatches between instances
        log.info("Generating JWT for user='{}'. signingKey hashCode={}", username, signingKey.hashCode());

        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();

    }

    /**
     * Get username from JWT token
     */
    public String getUsernameFromJwtToken(String token) {
        ensureSigningKey();
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (JwtException e) {
            // Re-throw a more specific exception for callers to handle/log
            log.error("Failed to parse/validate JWT when extracting username: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Check valid token
     */
    public boolean validateJwtToken(String token) {
        if (signingKey == null) {
            log.error("Cannot validate JWT token: signing key is not configured. Set JWT_SECRET or jwt.secret.");
            return false;
        }
        try {
            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
            log.info("Validating token using signingKey hashCode: {}", signingKey.hashCode());
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}" ,e.getMessage());
        } catch (io.jsonwebtoken.security.SecurityException e) {
            // catch the newer security exception for signature problems
            log.error("JWT signature does not match: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}
