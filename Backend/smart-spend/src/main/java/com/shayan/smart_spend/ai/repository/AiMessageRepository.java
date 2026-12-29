package com.shayan.smart_spend.ai.repository;

import com.shayan.smart_spend.ai.entity.AiConversationEntity;
import com.shayan.smart_spend.ai.entity.AiMessageEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AiMessageRepository
        extends JpaRepository<AiMessageEntity, Long> {

    List<AiMessageEntity> findByConversationOrderBySequenceNumberAsc(
            AiConversationEntity conversation
    );

    /**
     * Retrieves the newest messages of a conversation, newest first.
     * The page size limits how many messages are returned.
     */
    List<AiMessageEntity> findByConversationOrderBySequenceNumberDesc(
            AiConversationEntity conversation,
            Pageable pageable
    );

    /**
     * Returns the highest sequence number in a conversation, or 0 if it has no messages.
     */
    @Query("""
        SELECT COALESCE(MAX(m.sequenceNumber), 0)
        FROM AiMessageEntity m
        WHERE m.conversation = :conversation
        """)
    Long findMaxSequenceNumber(
            @Param("conversation") AiConversationEntity conversation
    );
}
