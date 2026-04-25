package com.example.usermanagement.dto;

import jakarta.validation.constraints.Size;

/**
 * UpdateUserRequest DTO
 * 
 * Used for: PUT /api/users/{id}
 * Purpose: Update user name and password
 * 
 * Note: Email is NOT updatable (unique constraint)
 */
public record UpdateUserRequest(

    /**
     * New name (optional - can be null)
     * If provided, must be 2-100 characters
     */
    @Size(min = 2, max = 100, message = "Name must be between 2-100 characters")
    String name,

    /**
     * New password (optional - can be null)
     * If provided, must be at least 8 characters
     */
    @Size(min = 8, message = "Password must be at least 8 characters")
    String password

) {
    // Both fields are optional
    // At least one should be provided for an update to make sense
}
