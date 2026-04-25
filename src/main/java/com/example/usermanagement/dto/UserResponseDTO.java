package com.example.usermanagement.dto;

import java.time.LocalDateTime;

/**
 * UserResponseDTO
 * 
 * Used for: All API responses
 * Purpose: Send user data to frontend (WITHOUT sensitive info like PASSWORD)
 * 
 * Notice: NO PASSWORD FIELD!
 * This ensures we NEVER send passwords to frontend, even accidentally.
 */
public record UserResponseDTO(

    /**
     * User's unique ID
     */
    Long id,

    /**
     * User's full name
     */
    String name,

    /**
     * User's email
     */
    String email,

    /**
     * When this user account was created
     */
    LocalDateTime createdAt,

    /**
     * Is this user active?
     */
    Boolean isActive

) {
    // No password field = Better security!
}
