package com.shayan.smart_spend.ai.service;

import com.shayan.smart_spend.ai.entity.AiConversationEntity;
import com.shayan.smart_spend.ai.entity.AiMessageEntity;
import com.shayan.smart_spend.ai.entity.MessageRole;

import java.util.List;

public interface AiConversationService {

    AiConversationEntity getOrCreateConversation(Long userId);

    List<AiMessageEntity> getMessages(
            AiConversationEntity conversation
    );

    /**
     * Retrieves the most recent messages of a conversation in chronological
     * order, limited by {@code ai.history.max-messages}. The returned window
     * always starts with a USER message.
     */
    List<AiMessageEntity> getRecentMessages(
            AiConversationEntity conversation
    );

    void saveMessage(
            AiConversationEntity conversation,
            MessageRole role,
            String content
    );

    /**
     * Saves a message together with optional backend action metadata.
     */
    void saveMessage(
            AiConversationEntity conversation,
            MessageRole role,
            String content,
            String actionMetadata
    );
}
