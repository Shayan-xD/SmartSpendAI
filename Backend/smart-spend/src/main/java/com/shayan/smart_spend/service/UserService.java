package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.request.ChangePasswordRequest;
import com.shayan.smart_spend.api.request.UpdateProfileRequest;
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
     * Changes a user's name and currency.
     *
     * @param id unique identifier of the user
     * @param request new profile values
     * @return updated user information
     */
    UserResponse updateProfile(Long id, UpdateProfileRequest request);

    /**
     * Changes a user's password.
     *
     * @param id unique identifier of the user
     * @param request current and new password
     * @throws IllegalArgumentException if the current password is wrong or the new one is the same
     */
    void changePassword(Long id, ChangePasswordRequest request);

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