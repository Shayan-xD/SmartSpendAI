package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.request.SavingGoalCreateRequest;
import com.shayan.smart_spend.api.request.SavingGoalUpdateRequest;
import com.shayan.smart_spend.api.response.SavingGoalResponse;
import com.shayan.smart_spend.entity.SavingGoalEntity;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.exception.ResourceNotFoundException;
import com.shayan.smart_spend.mapper.SavingGoalMapper;
import com.shayan.smart_spend.repository.SavingGoalRepository;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.service.SavingGoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link SavingGoalService}.
 *
 * <p>Handles business operations related to saving goals and
 * coordinates interactions between users, saving goals, and
 * their respective repositories.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SavingGoalServiceImpl implements SavingGoalService {

    private final SavingGoalRepository savingGoalRepository;
    private final UserRepository userRepository;
    private final SavingGoalMapper savingGoalMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public SavingGoalResponse createSavingGoal(
            Long userId,
            SavingGoalCreateRequest request
    ) {
        UserEntity user = getUser(userId);

        SavingGoalEntity savingGoal = savingGoalMapper.toEntity(request);
        savingGoal.setUser(user);

        SavingGoalEntity savedSavingGoal =
                savingGoalRepository.save(savingGoal);

        return savingGoalMapper.toResponse(savedSavingGoal);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SavingGoalResponse getSavingGoalById(
            Long userId,
            Long savingGoalId
    ) {
        SavingGoalEntity savingGoal = getUserSavingGoal(
                userId,
                savingGoalId
        );

        return savingGoalMapper.toResponse(savingGoal);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<SavingGoalResponse> getAllSavingGoals(Long userId) {

        getUser(userId);

        return savingGoalRepository.findByUserId(userId)
                .stream()
                .map(savingGoalMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public SavingGoalResponse updateSavingGoal(
            Long userId,
            Long savingGoalId,
            SavingGoalUpdateRequest request
    ) {
        SavingGoalEntity savingGoal = getUserSavingGoal(
                userId,
                savingGoalId
        );

        savingGoalMapper.updateEntity(
                request,
                savingGoal
        );

        return savingGoalMapper.toResponse(savingGoal);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteSavingGoal(
            Long userId,
            Long savingGoalId
    ) {
        SavingGoalEntity savingGoal = getUserSavingGoal(
                userId,
                savingGoalId
        );

        savingGoalRepository.delete(savingGoal);
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userId unique identifier of the user
     * @return user entity
     * @throws RuntimeException if the user does not exist
     */
    private UserEntity getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + userId
                        )
                );
    }

    /**
     * Retrieves a saving goal belonging to a specific user.
     *
     * <p>Checking both the saving goal ID and user ID prevents
     * a user from accessing another user's saving goal.</p>
     *
     * @param userId unique identifier of the user
     * @param savingGoalId unique identifier of the saving goal
     * @return saving goal entity
     * @throws RuntimeException if the saving goal does not exist
     *                           for the specified user
     */
    private SavingGoalEntity getUserSavingGoal(
            Long userId,
            Long savingGoalId
    ) {
        return savingGoalRepository
                .findByIdAndUserId(
                        savingGoalId,
                        userId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Saving goal not found with id: "
                                        + savingGoalId
                        )
                );
    }
}