package com.example.usermanagement.controllers;

import com.example.usermanagement.dto.*;
import com.example.usermanagement.security.JwtTokenProvider;
import com.example.usermanagement.services.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController - Handles Authentication APIs
 * 
 * @RestController: Marks this as a REST controller
 *                 Returns JSON responses (not HTML)
 * 
 * @RequestMapping("/api/auth"): Base path for all endpoints in this controller
 * 
 * PUBLIC ENDPOINTS:
 * - POST /api/auth/register - Register new user
 * - POST /api/auth/login - User login
 * - POST /api/auth/validate-token - Validate JWT token
 * 
 * No authentication required for these endpoints (@PreAuthorize not used)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // ============================================
    // LOGGER
    // ============================================
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    // ============================================
    // DEPENDENCIES
    // ============================================

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // ============================================
    // ENDPOINT 1: USER REGISTRATION
    // ============================================

    /**
     * Register a new user
     * 
     * HTTP Method: POST
     * Endpoint: /api/auth/register
     * 
     * Request Body:
     * {
     *   "name": "John Doe",
     *   "email": "john@example.com",
     *   "password": "SecurePass123"
     * }
     * 
     * Success Response (201 Created):
     * {
     *   "success": true,
     *   "message": "User registered successfully",
     *   "data": {
     *     "id": 1,
     *     "name": "John Doe",
     *     "email": "john@example.com",
     *     "createdAt": "2024-01-15T10:30:00",
     *     "isActive": true
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Error Response (409 Conflict):
     * {
     *   "success": false,
     *   "message": "Email already registered: john@example.com",
     *   "data": null,
     *   "timestamp": 1234567890
     * }
     * 
     * @param request UserRegistrationRequest (validated by @Valid)
     * @return ResponseEntity with ApiResponseDTO
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> register(
            @Valid @RequestBody UserRegistrationRequest request) {

        // STEP 1: Call service to register user
        // Service validates and throws exceptions if needed
        UserResponseDTO userResponse = userService.register(request);

        // STEP 2: Return 201 Created with user data
        return ResponseEntity
                .status(HttpStatus.CREATED)  // HTTP 201
                .body(ApiResponseDTO.success("User registered successfully", userResponse));
    }

    // ============================================
    // ENDPOINT 2: USER LOGIN
    // ============================================

    /**
     * Authenticate user and return JWT token
     * 
     * HTTP Method: POST
     * Endpoint: /api/auth/login
     * 
     * Request Body:
     * {
     *   "email": "john@example.com",
     *   "password": "SecurePass123"
     * }
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "Login successful",
     *   "data": {
     *     "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *     "user": {
     *       "id": 1,
     *       "name": "John Doe",
     *       "email": "john@example.com",
     *       "createdAt": "2024-01-15T10:30:00",
     *       "isActive": true
     *     },
     *     "tokenType": "Bearer"
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * How to use the token:
     * 1. Frontend stores token in localStorage
     * 2. On next request, add header:
     *    Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     * 3. Server validates token and allows request
     * 
     * Error Response (401 Unauthorized):
     * {
     *   "success": false,
     *   "message": "Invalid email or password",
     *   "data": null,
     *   "timestamp": 1234567890
     * }
     * 
     * @param request UserLoginRequest (validated by @Valid)
     * @return ResponseEntity with ApiResponseDTO containing token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> login(
            @Valid @RequestBody UserLoginRequest request) {

        // STEP 1: Call service to authenticate user
        // Service validates credentials and throws exception if invalid
        AuthResponseDTO authResponse = userService.login(request);

        // STEP 2: Return 200 OK with token
        return ResponseEntity
                .ok()  // HTTP 200
                .body(ApiResponseDTO.success("Login successful", authResponse));
    }

    // ============================================
    // ENDPOINT 3: VALIDATE TOKEN (Optional)
    // ============================================

    /**
     * Validate JWT token
     * 
     * HTTP Method: POST
     * Endpoint: /api/auth/validate-token
     * 
     * Request Body:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * }
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "Token is valid",
     *   "data": {
     *     "valid": true,
     *     "email": "john@example.com"
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Invalid Token Response (200 OK):
     * {
     *   "success": true,
     *   "message": "Token validation result",
     *   "data": {
     *     "valid": false,
     *     "email": null
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Useful for:
     * - Frontend checking if stored token is still valid before making request
     * - Debugging token issues
     * 
     * @param request Contains token to validate
     * @return ResponseEntity with validation result
     */
    @PostMapping("/validate-token")
    public ResponseEntity<ApiResponseDTO<TokenValidationResponse>> validateToken(
            @RequestBody TokenValidationRequest request) {

        try {
            // Validate token
            boolean isValid = jwtTokenProvider.validateToken(request.token());

            String email = null;
            if (isValid) {
                email = jwtTokenProvider.getEmailFromToken(request.token());
            }

            // Return validation result
            TokenValidationResponse response = new TokenValidationResponse(isValid, email);

            return ResponseEntity
                    .ok()
                    .body(ApiResponseDTO.success("Token validation result", response));

        } catch (Exception e) {
            TokenValidationResponse response = new TokenValidationResponse(false, null);
            return ResponseEntity
                    .ok()
                    .body(ApiResponseDTO.success("Token validation result", response));
        }
    }

    // ============================================
    // HELPER RECORDS FOR TOKEN VALIDATION
    // ============================================

    /**
     * Request body for token validation
     */
    public record TokenValidationRequest(String token) {}

    /**
     * Response for token validation
     */
    public record TokenValidationResponse(boolean valid, String email) {}
}
