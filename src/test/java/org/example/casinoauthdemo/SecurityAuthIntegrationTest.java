package org.example.casinoauthdemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void authenticatedPlayerAccessGame_success() throws Exception {
        // Generate token
        String token = generateToken("player1", "platform1");

        // Access allowed game
        mockMvc.perform(post("/games/game1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Welcome to game1")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("player1")));
    }

    @Test
    void nonAuthenticatedPlayerAccessGame_unauthorized() throws Exception {
        // Access without token
        mockMvc.perform(post("/games/game1"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Access denied: Authentication required"));
    }

    @Test
    void playerWithInvalidTokenAccessGame_unauthorized() throws Exception {
        // Access with invalid token
        mockMvc.perform(post("/games/game1")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void gameNotAllowedForPlatform_forbidden() throws Exception {
        // Generate token for platform1
        String token = generateToken("player1", "platform1");

        // Try to access gameNotForPlatform1 (not allowed for platform1)
        mockMvc.perform(post("/games/gameNotForPlatform1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void platform_canAccessGame() throws Exception {
        // Generate token for platform2
        String token = generateToken("player2", "platform2");

        // Access game3 (allowed for platform2)
        mockMvc.perform(post("/games/game3")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Welcome to game3")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("player2")));
    }

    @Test
    void crossPlatformTokenValidation_canAccessGame() throws Exception {
        // Both platforms can access game1
        String platform1Token = generateToken("player1", "platform1");
        String platform2Token = generateToken("player2", "platform2");

        mockMvc.perform(post("/games/game1")
                        .header("Authorization", "Bearer " + platform1Token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/games/game1")
                        .header("Authorization", "Bearer " + platform2Token))
                .andExpect(status().isOk());
    }

    @Test
    void malformedAuthorizationHeaders_unauthorized() throws Exception {
        String[] malformedHeaders = {
                "Basic token123",   // Wrong auth type
                "bearer token123",  // Wrong case
                "Bearer ",          // Empty token
        };

        for (String authHeader : malformedHeaders) {
            mockMvc.perform(post("/games/game1")
                            .header("Authorization", authHeader))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void unknownPlatformTokenGeneration_unauthorized() throws Exception {
        // Try to generate token for unknown platform
        mockMvc.perform(post("/test/token")
                        .param("playerId", "player1")
                        .param("platformId", "unknownPlatform"))
                .andExpect(status().isUnauthorized());
    }

    private String generateToken(String playerId, String platformId) throws Exception {
        MvcResult result = mockMvc.perform(post("/test/token")
                        .param("playerId", playerId)
                        .param("platformId", platformId))
                .andExpect(status().isOk())
                .andReturn();

        return result.getResponse().getContentAsString();
    }
}
