package com.example.usermanagement.config;

import com.example.usermanagement.dto.ApiResponseDTO;
import com.example.usermanagement.exceptions.EmailAlreadyExistsException;
import com.example.usermanagement.exceptions.InvalidCredentialsException;
import com.example.usermanagement.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler - Handles all exceptions in the application
 * 
 * @RestControllerAdvice: 
 * - Applies to all @RestController classes
 * - Catches exceptions from any controller
 * - Converts exceptions to proper HTTP responses
 * 
 * Benefits:
 * 1. Consistent error responses across all APIs
 * 2. Proper HTTP status codes (404, 409, 400, etc.)
 * 3. Clean error messages for clients
 * 4. Centralized error handling (no repetition)
 * 
 * What it does:
 * - Controller throws exception
 * - This handler catches it
 * - Converts to ApiResponseDTO
 * - Returns proper HTTP response
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ============================================
    // HANDLE RESOURCE NOT FOUND (404)
    // ============================================

    /**
     * Handle ResourceNotFoundException
     * 
     * Thrown when:
     * - User with given ID not found
     * - Trying to get/update/delete non-existent user
     * 
     * HTTP Status: 404 Not Found
     * 
     * @param ex ResourceNotFoundException
     * @return ResponseEntity with error response
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleResourceNotFound(
            ResourceNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)  // HTTP 404
                .body(ApiResponseDTO.error(ex.getMessage()));
    }

    // ============================================
    // HANDLE EMAIL ALREADY EXISTS (409)
    // ============================================

    /**
     * Handle EmailAlreadyExistsException
     * 
     * Thrown when:
     * - Trying to register with email that already exists
     * 
     * HTTP Status: 409 Conflict
     * 
     * @param ex EmailAlreadyExistsException
     * @return ResponseEntity with error response
     */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)  // HTTP 409
                .body(ApiResponseDTO.error(ex.getMessage()));
    }

    // ============================================
    // HANDLE INVALID CREDENTIALS (401)
    // ============================================

    /**
     * Handle InvalidCredentialsException
     * 
     * Thrown when:
     * - Email not found during login
     * - Password incorrect
     * 
     * HTTP Status: 401 Unauthorized
     * 
     * @param ex InvalidCredentialsException
     * @return ResponseEntity with error response
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleInvalidCredentials(
            InvalidCredentialsException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)  // HTTP 401
                .body(ApiResponseDTO.error(ex.getMessage()));
    }

    // ============================================
    // HANDLE VALIDATION ERRORS (400)
    // ============================================

    /**
     * Handle validation errors from @Valid annotations
     * 
     * Thrown when:
     * - @NotBlank violated
     * - @Email format invalid
     * - @Size constraints violated
     * - Any @Validated constraint fails
     * 
     * HTTP Status: 400 Bad Request
     * 
     * Example:
     * Request: { "name": "", "email": "invalid", "password": "123" }
     * 
     * Errors:
     * - name: is required (NotBlank)
     * - email: should be valid email (Email)
     * - password: must be at least 8 characters (Size)
     * 
     * @param ex MethodArgumentNotValidException
     * @return ResponseEntity with field-level errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<?>> handleValidationException(
            MethodArgumentNotValidException ex) {

        // Collect all field errors
        Map<String, String> errors = new HashMap<>();

        // Iterate through all binding results
        ex.getBindingResult()
                .getAllErrors()
                .forEach((error) -> {
                    String fieldName = ((FieldError) error).getField();
                    String errorMessage = error.getDefaultMessage();
                    errors.put(fieldName, errorMessage);
                });

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)  // HTTP 400
                .body(ApiResponseDTO.error("Validation failed: " + errors.toString()));

        // Response example:
        // {
        //   "success": false,
        //   "message": "Validation failed: {name=is required, email=should be valid email}",
        //   "data": null,
        //   "timestamp": 1234567890
        // }
    }

    // ============================================
    // HANDLE GENERIC EXCEPTIONS (500)
    // ============================================

    /**
     * Handle all other uncaught exceptions
     * 
     * Generic fallback for any exception not specifically handled above
     * 
     * HTTP Status: 500 Internal Server Error
     * 
     * @param ex Exception (any exception not caught above)
     * @return ResponseEntity with generic error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<?>> handleGenericException(Exception ex) {

        // Log the error (in production, use proper logging)
        System.err.println("Unexpected error: " + ex.getMessage());
        ex.printStackTrace();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)  // HTTP 500
                .body(ApiResponseDTO.error("Internal server error: " + ex.getMessage()));
    }
}
