package com.shayan.smart_spend.ai.repository;

import com.shayan.smart_spend.ai.entity.AiConversationEntity;
import com.shayan.smart_spend.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiConversationRepository
        extends JpaRepository<AiConversationEntity, Long> {

    Optional<AiConversationEntity> findByUser(UserEntity user);
}