package com.example.usermanagement.exceptions;

/**
 * Custom Exception: User not found
 * 
 * Thrown when:
 * - Trying to get/update/delete a user that doesn't exist
 * - Finding user by email that doesn't exist
 * 
 * Example:
 * throw new ResourceNotFoundException("User not found with ID: 1");
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructor with message
     * @param message Error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause The root cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
