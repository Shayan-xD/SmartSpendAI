package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.request.ChangePasswordRequest;
import com.shayan.smart_spend.api.request.UpdateProfileRequest;
import com.shayan.smart_spend.api.response.UserResponse;
import com.shayan.smart_spend.security.CurrentUserId;
import com.shayan.smart_spend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the signed-in user's own profile.
 *
 * <p>The user always comes from the JWT, so nobody can read or change
 * another user's profile.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    /**
     * Returns the signed-in user's profile.
     */
    @GetMapping
    public ResponseEntity<UserResponse> getProfile(@CurrentUserId Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    /**
     * Changes the signed-in user's name and currency.
     */
    @PutMapping
    public ResponseEntity<UserResponse> updateProfile(
            @CurrentUserId Long userId,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(userService.updateProfile(userId, request));
    }

    /**
     * Changes the signed-in user's password.
     */
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @CurrentUserId Long userId,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        userService.changePassword(userId, request);
        return ResponseEntity.noContent().build();
    }
}
