package org.example.casinoauthdemo.service.auth;

import lombok.RequiredArgsConstructor;
import org.example.casinoauthdemo.model.auth.AuthToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service for Spring Security @PreAuthorize game access authorization.
 * Safely validates authentication context and delegates to AuthService.
 */
@Service
@RequiredArgsConstructor
public class GameAuthorizationService {

    private final AuthService authService;

    /**
     * Determines if authenticated user can access the specified game.
     * Used by @PreAuthorize annotations for declarative security.
     *
     * @param gameId         the game identifier
     * @param authentication the Spring Security authentication context
     * @return true if access is allowed, false otherwise
     */
    public boolean canAccessGame(String gameId, Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return false;
        }

        if (!(authentication.getPrincipal() instanceof AuthToken authToken)) {
            return false;
        }

        return authService.isGameAllowed(gameId, authToken.platformId());
    }
}
