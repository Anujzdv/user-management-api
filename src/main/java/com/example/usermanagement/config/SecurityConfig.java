package com.example.usermanagement.config;

import com.example.usermanagement.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * Security Configuration - Spring Security setup
 * 
 * @Configuration: Marks this as a configuration class
 * @EnableWebSecurity: Enables Spring Security for this application
 * 
 * This class configures:
 * 1. Password encoding (BCrypt)
 * 2. Authentication manager
 * 3. API endpoint security rules
 * 4. JWT filter registration
 * 5. CORS (Cross-Origin Resource Sharing)
 * 6. CSRF protection
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * PASSWORD ENCODER BEAN
     * 
     * BCript: Industry-standard password hashing algorithm
     * - One-way encryption (can't be reversed)
     * - Adds salt (random data) to prevent rainbow table attacks
     * - Includes work factor (adjustable security level)
     * 
     * NEVER store plain text passwords!
     * 
     * When user registers:
     *   plainPassword = "SecurePass123"
     *   hashedPassword = $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36aiRFm
     * 
     * When user logs in:
     *   User sends: "SecurePass123"
     *   We hash it and compare with stored hash
     *   If they match, password is correct!
     * 
     * @return PasswordEncoder bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AUTHENTICATION MANAGER BEAN
     * 
     * Central class for authentication logic
     * Used to authenticate users
     * 
     * @param config Spring Security authentication configuration
     * @return AuthenticationManager bean
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * SECURITY FILTER CHAIN
     * 
     * Defines security rules for all API endpoints
     * 
     * @param http HttpSecurity object to configure
     * @return Configured SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ============================================
                // 1. DISABLE CSRF (we use JWT, not sessions)
                // ============================================
                // CSRF = Cross-Site Request Forgery protection
                // Only needed for session-based auth, not JWT
                .csrf(csrf -> csrf.disable())

                // ============================================
                // 2. SESSION MANAGEMENT
                // ============================================
                // SessionCreationPolicy.STATELESS = Don't create server sessions
                // JWT is stateless (everything in the token)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // AUTHORIZE REQUESTS (Which endpoints need auth?)
                // ============================================
                .authorizeHttpRequests(auth -> auth

                        // PUBLIC ENDPOINTS (no authentication needed)
                        // Health check endpoints (for monitoring/liveness probes)
                        // Note: Context path is /api, so health endpoints are at /api/health
                        .requestMatchers(new AntPathRequestMatcher("/api/health")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/health/status")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/health")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/health/status")).permitAll()
                        
                        // Registration and login are public
                        .requestMatchers(new AntPathRequestMatcher("/api/auth/register", "POST")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/auth/login", "POST")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/auth/validate-token", "POST")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/users/check-email/**", "GET")).permitAll()

                        // H2 CONSOLE (for development only)
                        // Remove this in production!
                        .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()

                        // ALL OTHER REQUESTS (require authentication)
                        .anyRequest().authenticated()
                )

                // ============================================
                // 4. EXCEPTION HANDLING
                // ============================================
                .exceptionHandling(ex -> ex
                        // When authentication fails
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Unauthorized - Invalid or missing token\"}");
                        })
                )

                // ============================================
                // 5. ADD JWT FILTER
                // ============================================
                // Register our JWT filter
                // It runs BEFORE the standard UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // ============================================
                // 6. CORS (Allow requests from frontend)
                // ============================================
                .cors(cors -> cors.configurationSource(corsConfigurationSource()));

        // Allow frames in H2 console (for development)
        http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

        return http.build();
    }

    /**
     * CORS CONFIGURATION
     * 
     * CORS = Cross-Origin Resource Sharing
     * Allows requests from other domains (frontend)
     * 
     * Example:
     * - Backend runs on: http://localhost:8080
     * - Frontend runs on: http://localhost:3000
     * Without CORS, browser blocks requests!
     * 
     * @return CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow requests from these origins
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:3001"));

        // Allow these HTTP methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Allow these headers
        configuration.setAllowedHeaders(Collections.singletonList("*"));

        // Allow sending credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);

        // In how many seconds CORS preflight request is valid?
        configuration.setMaxAge(3600L);

        // Convert to URL-based configuration
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
