package com.example.usermanagement.exceptions;

/**
 * Custom Exception: Email already in use
 * 
 * Thrown when:
 * - Trying to register with an email that already exists
 * 
 * Example:
 * throw new EmailAlreadyExistsException("Email already registered: john@example.com");
 */
public class EmailAlreadyExistsException extends RuntimeException {

    /**
     * Constructor with message
     * @param message Error message
     */
    public EmailAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause The root cause
     */
    public EmailAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
