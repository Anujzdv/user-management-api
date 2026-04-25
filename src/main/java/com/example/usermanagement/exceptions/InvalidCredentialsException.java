package com.example.usermanagement.exceptions;

/**
 * Custom Exception: Invalid credentials
 * 
 * Thrown when:
 * - Email or password is incorrect during login
 * - Used for security (doesn't reveal if email exists or password is wrong)
 * 
 * Example:
 * throw new InvalidCredentialsException("Invalid email or password");
 */
public class InvalidCredentialsException extends RuntimeException {

    /**
     * Constructor with message
     * @param message Error message
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause The root cause
     */
    public InvalidCredentialsException(String message, Throwable cause) {
        super(message, cause);
    }
}
