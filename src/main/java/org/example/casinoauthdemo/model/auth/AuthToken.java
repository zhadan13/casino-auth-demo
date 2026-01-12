package org.example.casinoauthdemo.model.auth;

/**
 * Authentication token containing player and platform information.
 * Used as the principal in Spring Security authentication context.
 *
 * @param token      the JWT token string
 * @param playerId   unique identifier for the player
 * @param platformId unique identifier for the gaming platform
 */
public record AuthToken(String token, String playerId, String platformId) {
}
