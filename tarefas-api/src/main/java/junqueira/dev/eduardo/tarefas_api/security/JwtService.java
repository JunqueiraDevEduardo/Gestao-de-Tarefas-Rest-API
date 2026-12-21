package junqueira.dev.eduardo.tarefas_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import junqueira.dev.eduardo.tarefas_api.config.SecurityProperties;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    private final SecurityProperties properties;
    private final SecretKey signingKey;

    public JwtService(SecurityProperties properties) {
        // Store the custom settings once and derive an HMAC key for every token operation.
        this.properties = properties;
        this.signingKey = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username, String role) {
        // Subject identifies the authenticated user and role is included for authorization checks.
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claims(Map.of("role", role))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(properties.getJwt().getExpirationMs())))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        // Parsing also verifies the signature and expiration.
        return parseClaims(token).getSubject();
    }

    public String extractRole(String token) {
        // The role claim is used to build Spring Security authorities.
        Object role = parseClaims(token).get("role");
        return role == null ? null : role.toString();
    }

    public Instant extractExpiration(String token) {
        // Convert the JJWT date to Instant for consistent database-expiry comparisons.
        return parseClaims(token).getExpiration().toInstant();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (RuntimeException exception) {
            // Invalid, expired, or incorrectly signed tokens must be rejected by the filter.
            return false;
        }
    }

    private Claims parseClaims(String token) {
        // Use the configured signing key and automatically enforce the token expiration.
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
