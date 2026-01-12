package org.example.casinoauthdemo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.casinoauthdemo.model.auth.AuthToken;
import org.example.casinoauthdemo.service.auth.JwtService;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Spring Security filter for JWT token authentication.
 * Extracts and validates JWT tokens from Authorization header and sets security context.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String AUTH_HEADER_PREFIX = "Bearer";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        log.debug("Processing request to '{}'", request.getRequestURI());

        String authHeader = request.getHeader(AUTH_HEADER);

        if (authHeader != null && authHeader.startsWith(AUTH_HEADER_PREFIX)) {
            String token = authHeader.substring(7);

            try {
                AuthToken authToken = jwtService.validateAndParseToken(token);

                if (authToken != null) {
                    log.debug("Successfully authenticated Player '{}' from Platform '{}'",
                            authToken.playerId(), authToken.platformId());

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(authToken, null, Collections.emptyList());

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    log.debug("Invalid JWT token provided");
                }
            } catch (Exception e) {
                log.debug("Token validation failed: {}", e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
