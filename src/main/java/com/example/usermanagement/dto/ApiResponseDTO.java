package com.example.usermanagement.dto;

/**
 * ApiResponseDTO
 * 
 * Generic API Response Wrapper
 * Every API response will have this structure for consistency
 * 
 * Example Response:
 * {
 *   "success": true,
 *   "message": "User registered successfully",
 *   "data": { "id": 1, "name": "John", ... },
 *   "timestamp": "2024-01-15T10:30:00"
 * }
 */
public record ApiResponseDTO<T>(

    /**
     * Did the operation succeed?
     */
    boolean success,

    /**
     * Human-readable message
     */
    String message,

    /**
     * The actual data returned (generic type)
     * Can be a User, List of users, token, etc.
     */
    T data,

    /**
     * When this response was created
     */
    long timestamp

) {
    // Static helper methods

    /**
     * Success response with data
     */
    public static <T> ApiResponseDTO<T> success(String message, T data) {
        return new ApiResponseDTO<>(true, message, data, System.currentTimeMillis());
    }

    /**
     * Success response without data
     */
    public static <T> ApiResponseDTO<T> success(String message) {
        return new ApiResponseDTO<>(true, message, null, System.currentTimeMillis());
    }

    /**
     * Error response
     */
    public static <T> ApiResponseDTO<T> error(String message) {
        return new ApiResponseDTO<>(false, message, null, System.currentTimeMillis());
    }
}
