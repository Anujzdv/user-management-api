package com.example.usermanagement.dto;

/**
 * AuthResponseDTO
 * 
 * Used for: POST /api/auth/login response
 * Purpose: Return JWT token after successful login
 * 
 * The client will receive this token and use it in future requests
 * Format: "Authorization: Bearer {token}"
 */
public record AuthResponseDTO(

    /**
     * JWT Token - Use this for authentication
     * Include in header: Authorization: Bearer <token>
     */
    String token,

    /**
     * User details after successful login
     */
    UserResponseDTO user,

    /**
     * Token type (always "Bearer" for JWT)
     */
    String tokenType

) {
    // Constructor helper
    public static AuthResponseDTO of(String token, UserResponseDTO user) {
        return new AuthResponseDTO(token, user, "Bearer");
    }
}
