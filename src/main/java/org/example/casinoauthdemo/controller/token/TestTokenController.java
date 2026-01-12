package org.example.casinoauthdemo.controller.token;

import lombok.RequiredArgsConstructor;
import org.example.casinoauthdemo.service.auth.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Test controller for JWT token generation.
 * Provides endpoints for generating test tokens during development and testing.
 */
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestTokenController {

    private final JwtService jwtService;

    /**
     * Generates a JWT token for testing purposes.
     *
     * @param playerId   unique identifier for the player
     * @param platformId unique identifier for the gaming platform
     * @return JWT token string
     */
    @PostMapping("/token")
    public ResponseEntity<String> generateToken(@RequestParam String playerId, @RequestParam String platformId) {
        String token = jwtService.generateToken(playerId, platformId);
        return ResponseEntity.ok(token);
    }
}
