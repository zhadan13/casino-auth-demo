package org.example.casinoauthdemo.service.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.example.casinoauthdemo.exception.AuthException;
import org.example.casinoauthdemo.model.auth.AuthToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * Service for JWT token generation and validation with platform-specific secrets.
 * Supports multiple gaming platforms with isolated cryptographic keys.
 */
@Slf4j
@Service
public class JwtService {

    private static final String PLAYER_ID_CLAIM = "playerId";
    private static final String PLATFORM_ID_CLAIM = "platformId";

    private final Map<String, SecretKey> platformSecrets;
    private final long tokenExpiration;

    public JwtService(@Value("${secret.platform1}") String platform1Secret,
                      @Value("${secret.platform2}") String platform2Secret,
                      @Value("${jwt.expiration}") long tokenExpiration) {
        this.platformSecrets = Map.of(
                "platform1", Keys.hmacShaKeyFor(platform1Secret.getBytes(StandardCharsets.UTF_8)),
                "platform2", Keys.hmacShaKeyFor(platform2Secret.getBytes(StandardCharsets.UTF_8))
        );
        this.tokenExpiration = tokenExpiration;
    }

    /**
     * Validates and parses a JWT token using platform-specific secrets.
     *
     * @param token the JWT token to validate
     * @return AuthToken if valid, null otherwise
     */
    public AuthToken validateAndParseToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }

        for (Map.Entry<String, SecretKey> entry : platformSecrets.entrySet()) {
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(entry.getValue())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                return new AuthToken(
                        token,
                        claims.get(PLAYER_ID_CLAIM, String.class),
                        claims.get(PLATFORM_ID_CLAIM, String.class)
                );
            } catch (JwtException e) {
                log.debug("Token validation failed with key '{}': '{}'", entry.getKey(), e.getMessage());
            }
        }

        log.debug("Invalid JWT token: no valid signature found");
        return null;
    }

    /**
     * Generates a JWT token for the specified player and platform.
     *
     * @param playerId   unique identifier for the player
     * @param platformId unique identifier for the gaming platform
     * @return signed JWT token
     * @throws IllegalArgumentException if platform is unknown
     */
    public String generateToken(String playerId, String platformId) {
        Objects.requireNonNull(playerId, "Player ID cannot be null");
        Objects.requireNonNull(platformId, "Platform ID cannot be null");

        SecretKey key = platformSecrets.get(platformId);
        if (key == null) {
            throw new AuthException("Unknown Platform '" + platformId + "'");
        }

        Instant now = Instant.now();
        Date issuedAt = Date.from(now);
        Date expiration = Date.from(now.plusMillis(tokenExpiration));

        return Jwts.builder()
                .claim(PLAYER_ID_CLAIM, playerId)
                .claim(PLATFORM_ID_CLAIM, platformId)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }
}
