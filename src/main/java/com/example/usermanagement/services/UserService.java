package com.example.usermanagement.services;

import com.example.usermanagement.dto.*;
import com.example.usermanagement.exceptions.EmailAlreadyExistsException;
import com.example.usermanagement.exceptions.InvalidCredentialsException;
import com.example.usermanagement.exceptions.ResourceNotFoundException;
import com.example.usermanagement.models.User;
import com.example.usermanagement.repositories.UserRepository;
import com.example.usermanagement.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UserService - Contains all user-related business logic
 * 
 * @Service: Marks this as a service component (Spring will manage it)
 * @Transactional: Automatically manages database transactions
 * 
 * What it does:
 * - User registration (password hashing)
 * - User login (password verification)
 * - User CRUD operations
 * - DTO conversion (User → UserResponseDTO)
 * 
 * Dependencies injected:
 * - UserRepository: Database access
 * - PasswordEncoder: BCrypt password hashing
 * - JwtTokenProvider: JWT token generation
 */
@Service
@Transactional
public class UserService {

    // ============================================
    // LOGGER
    // ============================================
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    // ============================================
    // DEPENDENCIES (Injected by Spring)
    // ============================================

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // ============================================
    // USER REGISTRATION
    // ============================================

    /**
     * Register a new user
     * 
     * Business Logic:
     * 1. Check if email already exists
     * 2. Validate password strength
     * 3. Hash password using BCrypt
     * 4. Save user to database
     * 5. Return user data (without password)
     * 
     * @param request UserRegistrationRequest (name, email, password)
     * @return UserResponseDTO (newly created user)
     * @throws EmailAlreadyExistsException if email already registered
     */
    public UserResponseDTO register(UserRegistrationRequest request) {
        
        // STEP 1: Check if email already exists
        if (userRepository.existsByEmail(request.email())) {
            // Email already registered!
            throw new EmailAlreadyExistsException(
                    "Email already registered: " + request.email());
        }

        // STEP 2: Create new User entity
        User newUser = new User();
        newUser.setName(request.name());
        newUser.setEmail(request.email());

        // STEP 3: Hash password using BCrypt
        // NEVER store plain text passwords!
        String hashedPassword = passwordEncoder.encode(request.password());
        newUser.setPassword(hashedPassword);

        // User starts as active (is_active = true)
        newUser.setIsActive(true);

        // STEP 4: Save to database (JPA auto-generates ID)
        User savedUser = userRepository.save(newUser);

        // STEP 5: Convert to DTO and return
        // Notice: DTO doesn't include password!
        return mapToUserResponseDTO(savedUser);
    }

    // ============================================
    // USER LOGIN
    // ============================================

    /**
     * Authenticate user and return JWT token
     * 
     * Business Logic:
     * 1. Find user by email
     * 2. Verify password (compare plain text with hashed)
     * 3. Generate JWT token
     * 4. Return token and user data
     * 
     * @param request UserLoginRequest (email, password)
     * @return AuthResponseDTO (token + user data)
     * @throws InvalidCredentialsException if email not found or password wrong
     */
    public AuthResponseDTO login(UserLoginRequest request) {
        logger.info("Login attempt for email: {}", request.email());
        
        // STEP 1: Find user by email
        Optional<User> userOptional = userRepository.findByEmail(request.email());

        // STEP 2: Check if user exists
        if (userOptional.isEmpty()) {
            // Email not found (for security, don't reveal this)
            logger.warn("Login failed: User not found for email: {}", request.email());
            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        User user = userOptional.get();

        // STEP 3: Verify password
        // Uses BCrypt to compare plain password with hashed password
        // It doesn't decrypt the hash, instead hashes the input and compares
        boolean passwordMatches = passwordEncoder.matches(
                request.password(),           // Plain text password from user
                user.getPassword()            // Hashed password from database
        );

        if (!passwordMatches) {
            // Password incorrect
            logger.warn("Login failed: Invalid password for email: {}", request.email());
            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        // STEP 4: Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getEmail());
        logger.info("Login successful for email: {}", request.email());

        // STEP 5: Build response
        UserResponseDTO userResponse = mapToUserResponseDTO(user);
        return AuthResponseDTO.of(token, userResponse);
    }

    // ============================================
    // CRUD OPERATIONS
    // ============================================

    /**
     * Get user by ID
     * 
     * @param id User ID
     * @return UserResponseDTO
     * @throws ResourceNotFoundException if user not found
     */
    public UserResponseDTO getUserById(Long id) {
        // Find user by ID
        Optional<User> userOptional = userRepository.findById(id);

        // Throw exception if not found
        if (userOptional.isEmpty()) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + id);
        }

        return mapToUserResponseDTO(userOptional.get());
    }

    /**
     * Get all active users
     * 
     * Uses soft delete pattern: only returns is_active = true users
     * 
     * @param pageable Pagination info (page, size, sort)
     * @return Page of UserResponseDTO with pagination
     */
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        logger.debug("Fetching users with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<User> activeUsers = userRepository.findByIsActiveTrue(pageable);
        return activeUsers.map(this::mapToUserResponseDTO);
    }

    /**
     * Get all active users (non-paginated version for backward compatibility)
     * 
     * Uses soft delete pattern: only returns is_active = true users
     * 
     * @return List of UserResponseDTO
     */
    public List<UserResponseDTO> getAllUsersNonPaginated() {
        // Get only active users from database
        List<User> activeUsers = userRepository.findByIsActiveTrue();
        logger.info("Retrieved {} active users", activeUsers.size());

        // Convert to DTOs
        return activeUsers.stream()
                .map(this::mapToUserResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update user name and/or password
     * 
     * Business Logic:
     * 1. Find user by ID
     * 2. Update name if provided
     * 3. Update password if provided (hash it!)
     * 4. Save changes
     * 5. Return updated user data
     * 
     * @param id User ID
     * @param request UpdateUserRequest (new name and/or password)
     * @return Updated UserResponseDTO
     * @throws ResourceNotFoundException if user not found
     */
    public UserResponseDTO updateUser(Long id, UpdateUserRequest request) {
        logger.info("Updating user: ID={}", id);
        
        // STEP 1: Find user
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isEmpty()) {
            logger.warn("Update failed: User not found with ID: {}", id);
            throw new ResourceNotFoundException(
                    "User not found with ID: " + id);
        }

        User user = userOptional.get();

        // STEP 2: Update name if provided (not null)
        if (request.name() != null && !request.name().isEmpty()) {
            user.setName(request.name());
            logger.debug("Updated user name to: {}", request.name());
        }

        // STEP 3: Update password if provided (hash it!)
        if (request.password() != null && !request.password().isEmpty()) {
            String hashedPassword = passwordEncoder.encode(request.password());
            user.setPassword(hashedPassword);
            logger.debug("User password updated");
        }

        // STEP 4: Save changes (JPA persists to database)
        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully: ID={}, Email={}", id, user.getEmail());

        // STEP 5: Return updated user data
        return mapToUserResponseDTO(updatedUser);
    }

    /**
     * Delete user (Soft Delete)
     * 
     * Soft Delete Pattern:
     * - Don't actually remove record
     * - Mark user as inactive (is_active = false)
     * - Useful for compliance/audit trails
     * - Can be recovered if needed
     * 
     * @param id User ID
     * @throws ResourceNotFoundException if user not found
     */
    public void deleteUser(Long id) {
        
        // STEP 1: Find user
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isEmpty()) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + id);
        }

        User user = userOptional.get();

        // STEP 2: Mark as inactive instead of deleting
        user.setIsActive(false);

        // STEP 3: Save (soft delete completed)
        userRepository.save(user);
    }

    /**
     * Get currently authenticated user's profile
     * 
     * Used when user wants to see their own profile
     * Email comes from JWT token (authenticated user)
     * 
     * @param email Authenticated user's email
     * @return UserResponseDTO
     * @throws ResourceNotFoundException if user not found
     */
    public UserResponseDTO getCurrentUserProfile(String email) {
        
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        return mapToUserResponseDTO(userOptional.get());
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    /**
     * Convert User Entity to UserResponseDTO
     * 
     * Why separate? 
     * - Entity includes password (stored hashed)
     * - DTO never includes password (security)
     * - DTO only has what we want to expose via API
     * 
     * @param user User entity
     * @return UserResponseDTO (without password)
     */
    private UserResponseDTO mapToUserResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getIsActive()
        );
    }

    /**
     * Validate password strength (Optional - for future enhancement)
     * 
     * This is where you could add rules like:
     * - Must contain uppercase letter
     * - Must contain number
     * - Must contain special character
     * etc.
     * 
     * For now, Spring validation (@Size) is enough
     * 
     * @param password Password to validate
     * @return true if strong, false otherwise
     */
    /*
    private boolean isPasswordStrong(String password) {
        // Has uppercase?
        if (!password.matches(".*[A-Z].*")) return false;
        
        // Has number?
        if (!password.matches(".*[0-9].*")) return false;
        
        // Has special character?
        if (!password.matches(".*[!@#$%^&*].*")) return false;
        
        return true;
    }
    */
}
