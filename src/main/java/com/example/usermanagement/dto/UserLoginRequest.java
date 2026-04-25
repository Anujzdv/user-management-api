package com.example.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * UserLoginRequest DTO
 * 
 * Used for: POST /api/auth/login
 * Purpose: Validate and receive user login credentials
 */
public record UserLoginRequest(

    /**
     * User's email for login
     */
    @Email(message = "Email should be valid")
    String email,

    /**
     * User's password (plain text - will be compared with hashed password in DB)
     */
    @NotBlank(message = "Password is required")
    String password

) {
    // Java Record with validation
}
