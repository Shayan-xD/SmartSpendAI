package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.request.ChangePasswordRequest;
import com.shayan.smart_spend.api.request.UpdateProfileRequest;
import com.shayan.smart_spend.api.response.UserResponse;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.exception.ResourceNotFoundException;
import com.shayan.smart_spend.mapper.UserMapper;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link UserService}.
 *
 * <p>Handles business operations related to application users
 * and communicates with the user repository.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse getUserById(Long id) {

        UserEntity user = findUser(id);

        return userMapper.toResponse(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteUser(Long id) {

        UserEntity user = findUser(id);

        userRepository.delete(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserResponse updateProfile(Long id, UpdateProfileRequest request) {
        UserEntity user = findUser(id);

        user.setName(request.name().trim());
        user.setCurrency(request.currency());

        return userMapper.toResponse(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        UserEntity user = findUser(id);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Your current password is incorrect.");
        }

        if (request.newPassword().equals(request.currentPassword())) {
            throw new IllegalArgumentException("Choose a password you aren't already using.");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    private UserEntity findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id)
                );
    }
}
