package com.example.usermanagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthenticationFilter - Intercepts every HTTP request
 * 
 * Flow:
 * 1. Request comes in with Authorization header
 * 2. Extract token from header
 * 3. Validate token
 * 4. If valid, set user in Spring Security context
 * 5. If invalid, pass without authentication (will be caught by @PreAuthorize)
 * 
 * @Component: Spring component (automatically managed)
 * 
 * OncePerRequestFilter: Ensures this filter runs only once per request
 * (Some servlet containers run filters multiple times)
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * FILTER LOGIC
     * 
     * Called for EVERY HTTP request
     * Checks if there's a valid JWT token
     * 
     * @param request HTTP request (contains headers)
     * @param response HTTP response
     * @param filterChain Chain of filters (passes control to next filter)
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // TRY TO EXTRACT TOKEN FROM REQUEST
        String token = extractTokenFromRequest(request);

        // IF TOKEN EXISTS AND IS VALID
        if (token != null && jwtTokenProvider.validateToken(token)) {
            // Extract email from token
            String userEmail = jwtTokenProvider.getEmailFromToken(token);

            if (userEmail != null) {
                // Create authentication object
                // This tells Spring Security: "This user is authenticated"
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userEmail,              // principal (who the user is)
                                null,                   // credentials (already verified by token)
                                null                    // authorities (we'll add this later)
                        );

                // Set authentication in Spring Security context
                // Now @PreAuthorize will know the user is authenticated
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // CONTINUE WITH NEXT FILTER
        // If no token or invalid token, request continues without authentication
        // @PreAuthorize will catch it and return 401
        filterChain.doFilter(request, response);
    }

    /**
     * SKIP FILTER FOR PUBLIC ENDPOINTS
     * 
     * Some endpoints don't need JWT (health checks, public info)
     * Skip JWT processing for these
     * 
     * Note: Spring Security's permitAll() in SecurityFilterChain handles public endpoints
     * This method is optional when permitAll() is properly configured
     * 
     * @param request HTTP request
     * @return true if filter should be skipped
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Debug: Log the actual path being checked
        System.out.println("[JWT FILTER] Checking path: " + path);
        
        // Skip JWT filtering for health check endpoints
        // Check both with and without /api prefix since context path handling varies
        boolean isHealth = path.contains("/health");
        boolean isAuth = path.contains("/auth/register") || path.contains("/auth/login") || path.contains("/auth/validate-token");
        
        return isHealth || isAuth;
    }

    /**
     * EXTRACT TOKEN FROM REQUEST HEADER
     * 
     * Header format:
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     * 
     * We extract the part after "Bearer "
     * 
     * @param request HTTP request
     * @return Token string, or null if not found
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        // Get Authorization header
        String bearerToken = request.getHeader("Authorization");

        // Check if header exists and starts with "Bearer "
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            // Extract token (remove "Bearer " prefix)
            // "Bearer abc123def456" → "abc123def456"
            return bearerToken.substring(7);
        }

        return null;  // No token found
    }
}
