package unit.tdtasia.demo.utils.auth;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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

        // If secret still missing or too short for HS256 (recommend >=32 bytes), generate a random key for dev
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            log.warn("JWT secret is missing or too short. Generating a random signing key for runtime only. " +
                    "Set a persistent JWT_SECRET (>=32 bytes) via env, application.properties or .env for production.");
            signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            try {
                signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                log.warn("Invalid JWT secret provided. Generating a random signing key for runtime only. Error: {}", e.getMessage());
                signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
            }
        }

        log.info("JWT initialized. Using expiration (ms) = {}", jwtExpirationMs);
    }

    /**
     * Create JWT from username
     */
    public String generateJwtToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Get username from JWT token
     */
    public String getUsernameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Check valid token
     */
    public boolean validateJwtToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}" ,e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}
