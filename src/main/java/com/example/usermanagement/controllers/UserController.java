package com.example.usermanagement.controllers;

import com.example.usermanagement.dto.ApiResponseDTO;
import com.example.usermanagement.dto.UpdateUserRequest;
import com.example.usermanagement.dto.UserResponseDTO;
import com.example.usermanagement.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UserController - Handles User CRUD APIs
 * 
 * @RestController: REST API endpoints (returns JSON)
 * @RequestMapping("/api/users"): Base path for all endpoints
 * @PreAuthorize("isAuthenticated()"): ALL endpoints require valid JWT token
 * 
 * PROTECTED ENDPOINTS (require JWT):
 * - GET /api/users/{id} - Get user by ID
 * - GET /api/users - Get all users
 * - GET /api/users/profile/me - Get current user's profile
 * - PUT /api/users/{id} - Update user
 * - DELETE /api/users/{id} - Delete user
 * 
 * To access these:
 * 1. Must have valid JWT token
 * 2. Include in header: Authorization: Bearer {token}
 * 3. If token invalid/expired, get 401 Unauthorized
 */
@RestController
@RequestMapping("/api/users")
@PreAuthorize("isAuthenticated()")  // ALL methods in this controller require authentication
public class UserController {

    // ============================================
    // DEPENDENCIES
    // ============================================

    @Autowired
    private UserService userService;

    // ============================================
    // ENDPOINT 1: GET USER BY ID
    // ============================================

    /**
     * Get user details by ID
     * 
     * HTTP Method: GET
     * Endpoint: /api/users/{id}
     * Authentication: Required (JWT)
     * 
     * Example:
     * GET /api/users/1
     * Authorization: Bearer eyJhbGc...
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "User retrieved successfully",
     *   "data": {
     *     "id": 1,
     *     "name": "John Doe",
     *     "email": "john@example.com",
     *     "createdAt": "2024-01-15T10:30:00",
     *     "isActive": true
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Error Response (404 Not Found):
     * {
     *   "success": false,
     *   "message": "User not found with ID: 1",
     *   "data": null,
     *   "timestamp": 1234567890
     * }
     * 
     * @param id User ID to retrieve
     * @return ResponseEntity with user details
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> getUserById(@PathVariable Long id) {

        // STEP 1: Call service to get user
        UserResponseDTO user = userService.getUserById(id);

        // STEP 2: Return 200 OK with user data
        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("User retrieved successfully", user));
    }

    // ============================================
    // ENDPOINT 2: GET ALL USERS
    // ============================================

    /**
     * Get all active users with pagination support
     * 
     * HTTP Method: GET
     * Endpoint: /api/users?page=0&size=10
     * Authentication: Required (JWT)
     * 
     * Query Parameters:
     * - page: Page number (0-indexed, default: 0)
     * - size: Items per page (default: 10)
     * - sort: Sort by field (optional, e.g., sort=name,asc)
     * 
     * Example:
     * GET /api/users?page=0&size=10&sort=name,asc
     * Authorization: Bearer eyJhbGc...
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "Users retrieved successfully",
     *   "data": {
     *     "content": [
     *       { "id": 1, "name": "John", "email": "john@example.com", ... },
     *       { "id": 2, "name": "Jane", "email": "jane@example.com", ... }
     *     ],
     *     "pageable": { "pageNumber": 0, "pageSize": 10 },
     *     "totalElements": 15,
     *     "totalPages": 2,
     *     "hasNext": true,
     *     "hasPrevious": false
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Why Pagination?
     * - Thousands of users in database
     * - Send 10 at a time, not all
     * - Better performance and UX
     * 
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @return ResponseEntity with paginated user list
     */
    @GetMapping
    public ResponseEntity<ApiResponseDTO<Page<UserResponseDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // STEP 1: Create Pageable object for pagination
        Pageable pageable = PageRequest.of(page, size);

        // STEP 2: Call service to get users with pagination
        Page<UserResponseDTO> users = userService.getAllUsers(pageable);

        // STEP 3: Return 200 OK with pagination data
        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("Users retrieved successfully", users));
    }

    // ============================================
    // ENDPOINT 3: GET CURRENT USER'S PROFILE
    // ============================================

    /**
     * Get the currently authenticated user's profile
     * 
     * HTTP Method: GET
     * Endpoint: /api/users/profile/me
     * Authentication: Required (JWT)
     * 
     * Example:
     * GET /api/users/profile/me
     * Authorization: Bearer eyJhbGc...
     * 
     * The server extracts user's email from JWT token
     * Returns the profile of logged-in user
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "Profile retrieved successfully",
     *   "data": {
     *     "id": 1,
     *     "name": "John Doe",
     *     "email": "john@example.com",
     *     "createdAt": "2024-01-15T10:30:00",
     *     "isActive": true
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * @return ResponseEntity with current user's profile
     */
    @GetMapping("/profile/me")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> getCurrentUserProfile() {

        // STEP 1: Get current user's email from JWT token
        // Spring Security context contains this after JWT validation
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        // STEP 2: Call service to get user profile
        UserResponseDTO user = userService.getCurrentUserProfile(userEmail);

        // STEP 3: Return 200 OK with profile
        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("Profile retrieved successfully", user));
    }

    // ============================================
    // ENDPOINT 4: UPDATE USER
    // ============================================

    /**
     * Update user details (name and/or password)
     * 
     * HTTP Method: PUT
     * Endpoint: /api/users/{id}
     * Authentication: Required (JWT)
     * 
     * Example:
     * PUT /api/users/1
     * Authorization: Bearer eyJhbGc...
     * Content-Type: application/json
     * {
     *   "name": "John Updated",
     *   "password": "NewSecurePass456"
     * }
     * 
     * Note: Both name and password are optional
     *       Provide only what you want to update
     * 
     * Request Examples:
     * 
     * 1. Update only name:
     * {
     *   "name": "Jane Doe"
     * }
     * 
     * 2. Update only password:
     * {
     *   "password": "NewPassword123"
     * }
     * 
     * 3. Update both:
     * {
     *   "name": "Jane Doe",
     *   "password": "NewPassword123"
     * }
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "User updated successfully",
     *   "data": {
     *     "id": 1,
     *     "name": "Jane Doe",
     *     "email": "john@example.com",
     *     "createdAt": "2024-01-15T10:30:00",
     *     "isActive": true
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Error Response (404 Not Found):
     * {
     *   "success": false,
     *   "message": "User not found with ID: 1",
     *   "data": null,
     *   "timestamp": 1234567890
     * }
     * 
     * @param id User ID to update
     * @param request UpdateUserRequest (name and/or password)
     * @return ResponseEntity with updated user
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        // STEP 1: Call service to update user
        UserResponseDTO updatedUser = userService.updateUser(id, request);

        // STEP 2: Return 200 OK with updated user data
        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("User updated successfully", updatedUser));
    }

    // ============================================
    // ENDPOINT 5: DELETE USER (Soft Delete)
    // ============================================

    /**
     * Delete user (Soft Delete)
     * 
     * HTTP Method: DELETE
     * Endpoint: /api/users/{id}
     * Authentication: Required (JWT)
     * 
     * Example:
     * DELETE /api/users/1
     * Authorization: Bearer eyJhbGc...
     * 
     * Note: This performs SOFT DELETE (not permanent deletion)
     *       User record stays in database but is_active = false
     *       User can be recovered if needed
     * 
     * Success Response (200 OK):
     * {
     *   "success": true,
     *   "message": "User deleted successfully",
     *   "data": null,
     *   "timestamp": 1234567890
     * }
     * 
     * Error Response (404 Not Found):
     * {
     *   "success": false,
     *   "message": "User not found with ID: 1",
     *   "data": null,
     *   "timestamp": 1234567890
     * }
     * 
     * What happens:
     * 1. Find user by ID
     * 2. Set is_active = false
     * 3. Save to database
     * 4. User can't login anymore (queries skip inactive users)
     * 5. But record is preserved for audit/recovery
     * 
     * @param id User ID to delete
     * @return ResponseEntity with success/error message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<?>> deleteUser(@PathVariable Long id) {

        // STEP 1: Call service to delete (soft delete) user
        userService.deleteUser(id);

        // STEP 2: Return 200 OK with success message
        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("User deleted successfully"));
    }

    // ============================================
    // BONUS: ENDPOINT 6 - CHECK IF EMAIL EXISTS
    // ============================================

    /**
     * Check if email is already registered
     * 
     * HTTP Method: GET
     * Endpoint: /api/users/check-email/{email}
     * Authentication: Optional (can call without JWT)
     * 
     * Useful for:
     * - Frontend validation (show error before submitting form)
     * - Registration form checking real-time
     * 
     * Response:
     * {
     *   "success": true,
     *   "message": "Email check complete",
     *   "data": {
     *     "exists": true,
     *     "email": "john@example.com"
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * @param email Email to check
     * @return ResponseEntity with existence check result
     */
    @GetMapping("/check-email/{email}")
    @PreAuthorize("permitAll()")  // Override class-level @PreAuthorize
    public ResponseEntity<ApiResponseDTO<?>> checkEmailExists(@PathVariable String email) {

        boolean exists = userRepository.existsByEmail(email);

        EmailCheckResponse response = new EmailCheckResponse(exists, email);

        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("Email check complete", response));
    }

    // Helper class for email check
    public record EmailCheckResponse(boolean exists, String email) {}

    @Autowired
    private com.example.usermanagement.repositories.UserRepository userRepository;
}
