package com.example.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * UserRegistrationRequest DTO
 * 
 * Used for: POST /api/auth/register
 * Purpose: Validate and receive user registration data from frontend
 * 
 * DTO = Data Transfer Object
 * We use DTOs instead of Entity directly because:
 * - We can validate input
 * - We don't expose database-specific fields
 * - Frontend doesn't need to know about internals
 */
public record UserRegistrationRequest(

    /**
     * User's full name
     * - @NotBlank: Cannot be empty
     * - Must be between 2-100 characters
     */
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2-100 characters")
    String name,

    /**
     * User's email
     * - @Email: Must be valid email format
     * - Unique constraint checked in Service layer
     */
    @Email(message = "Email should be valid")
    String email,

    /**
     * User's password
     * - Minimum 8 characters
     * - We'll hash this in Service layer using bcrypt
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    String password

) {
    // Java Record: Automatically creates constructor, getters, equals(), hashCode(), toString()
    // This is cleaner than traditional class with fields
}
