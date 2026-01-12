package org.example.casinoauthdemo.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.casinoauthdemo.model.auth.AuthToken;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * REST controller for game access mock endpoints.
 * Handles authenticated player requests to access games with platform-specific authorization.
 */
@Slf4j
@RestController
@RequestMapping("/games")
public class GameController {

    /**
     * Provides access to a specific game for authenticated players.
     *
     * @param gameId         the ID of the game to access
     * @param authentication the authenticated player's security context
     * @return welcome message if access is granted
     */
    @PostMapping("/{gameId}")
    @PreAuthorize("@gameAuthorizationService.canAccessGame(#gameId, authentication)")
    public ResponseEntity<String> accessGame(@PathVariable String gameId, Authentication authentication) {
        AuthToken authToken = (AuthToken) authentication.getPrincipal();

        log.info("Player '{}' from Platform '{}' accessed game '{}'",
                Objects.requireNonNull(authToken).playerId(), authToken.platformId(), gameId);

        return ResponseEntity.ok("Welcome to " + gameId + ", Player " + authToken.playerId());
    }
}
