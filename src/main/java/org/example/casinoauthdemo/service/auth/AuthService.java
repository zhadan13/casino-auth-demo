package org.example.casinoauthdemo.service.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Arrays;

/**
 * Service for managing game access permissions per gaming platform.
 * Maintains platform-specific game authorization rules.
 */
@Service
public class AuthService {

    private final Map<String, Set<String>> platformGames;

    public AuthService(@Value("${game.access.platform1}") String platform1Games,
                       @Value("${game.access.platform2}") String platform2Games) {
        this.platformGames = Map.of(
                "platform1", parseAllowedGames(platform1Games),
                "platform2", parseAllowedGames(platform2Games)
        );
    }

    private Set<String> parseAllowedGames(String gamesString) {
        return Arrays.stream(gamesString.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }

    /**
     * Checks if a game is allowed for the specified platform.
     *
     * @param gameId     the game identifier
     * @param platformId the platform identifier
     * @return true if game is allowed for platform, false otherwise
     */
    public boolean isGameAllowed(String gameId, String platformId) {
        Set<String> allowedGames = platformGames.get(platformId);
        return allowedGames != null && allowedGames.contains(gameId);
    }
}
