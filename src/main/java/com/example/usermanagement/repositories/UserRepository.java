package com.example.usermanagement.repositories;

import com.example.usermanagement.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

/**
 * UserRepository - Database Access Layer
 * 
 * @Repository: Spring marks this as a repository component (for dependency injection)
 * Extends JpaRepository<User, Long> where:
 *    User = Entity class
 *    Long = Type of primary key (id is Long)
 * 
 * JpaRepository provides BUILT-IN methods:
 * - save(user) - INSERT or UPDATE
 * - findById(id) - SELECT by ID
 * - findAll() - SELECT all users
 * - delete(user) - DELETE user
 * - count() - COUNT users
 * etc.
 * 
 * We add CUSTOM methods here for specific queries
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email
     * 
     * Method Name Query: Spring generates SQL based on method name!
     * findByEmail → SELECT * FROM users WHERE email = ?
     * 
     * Returns Optional<User> because:
     * - User might not exist
     * - Optional prevents NullPointerException
     * 
     * Usage:
     * Optional<User> user = userRepository.findByEmail("john@example.com");
     * if (user.isPresent()) {
     *     User foundUser = user.get();
     * }
     * 
     * @param email The email to search for
     * @return Optional containing user if found, empty if not
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if user exists (by email)
     * 
     * Method Name Query: existsByEmail → SELECT EXISTS(SELECT * FROM users WHERE email = ?)
     * 
     * Usage:
     * if (userRepository.existsByEmail("john@example.com")) {
     *     // Email already registered
     * }
     * 
     * @param email The email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Get all active users
     * 
     * Method Name Query: findByIsActiveTrue → SELECT * FROM users WHERE is_active = true
     * 
     * Useful for:
     * - Soft delete pattern (don't delete, just mark inactive)
     * - Show only active users
     * 
     * @return List of all active users
     */
    List<User> findByIsActiveTrue();

    /**
     * Get all active users with pagination
     * 
     * Allows splitting large result sets into pages
     * 
     * Usage:
     * Pageable pageable = PageRequest.of(0, 10);  // Page 0, 10 items per page
     * Page<User> page = userRepository.findByIsActiveTrue(pageable);
     * 
     * Returns:
     * - Content: List of users for this page
     * - Page number, size, total pages
     * - hasNext(), hasPrevious() convenience methods
     * 
     * @param pageable Pagination info (page number, size, sort)
     * @return Page of active users with pagination metadata
     */
    Page<User> findByIsActiveTrue(Pageable pageable);

    /**
     * Get all inactive users (deleted accounts)
     * 
     * @return List of all inactive users
     */
    List<User> findByIsActiveFalse();

}
