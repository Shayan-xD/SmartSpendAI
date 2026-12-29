package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.response.UserResponse;

import java.util.List;

/**
 * Provides business operations related to application users.
 *
 * <p>This service is responsible for retrieving and managing
 * user information. Authentication and JWT-related operations
 * are handled separately by {@code AuthService}.</p>
 */
public interface UserService {

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param id unique identifier of the user
     * @return user information
     * @throws RuntimeException if the user does not exist
     */
    UserResponse getUserById(Long id);

    /**
     * Retrieves all users.
     *
     * @return list of all users
     */
    List<UserResponse> getAllUsers();

    /**
     * Deletes a user by their unique identifier.
     *
     * @param id unique identifier of the user
     * @throws RuntimeException if the user does not exist
     */
    void deleteUser(Long id);
}