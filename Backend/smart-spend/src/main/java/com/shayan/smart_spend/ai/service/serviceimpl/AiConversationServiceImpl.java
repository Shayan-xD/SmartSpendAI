package com.shayan.smart_spend.ai.service.serviceimpl;

import com.shayan.smart_spend.ai.entity.AiConversationEntity;
import com.shayan.smart_spend.ai.entity.AiMessageEntity;
import com.shayan.smart_spend.ai.entity.MessageRole;
import com.shayan.smart_spend.ai.repository.AiConversationRepository;
import com.shayan.smart_spend.ai.repository.AiMessageRepository;
import com.shayan.smart_spend.ai.service.AiConversationService;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AiConversationServiceImpl implements AiConversationService {

    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final UserRepository userRepository;

    /**
     * Maximum number of previous messages sent to the extraction model.
     */
    @Value("${ai.history.max-messages:20}")
    private int maxHistoryMessages;

    @Override
    public AiConversationEntity getOrCreateConversation(Long userId) {

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + userId
                        )
                );

        return conversationRepository.findByUser(user)
                .orElseGet(() ->
                        conversationRepository.save(
                                AiConversationEntity.builder()
                                        .user(user)
                                        .build()
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiMessageEntity> getMessages(
            AiConversationEntity conversation
    ) {
        return messageRepository
                .findByConversationOrderBySequenceNumberAsc(
                        conversation
                );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiMessageEntity> getRecentMessages(
            AiConversationEntity conversation
    ) {

        List<AiMessageEntity> recentMessages = new ArrayList<>(
                messageRepository.findByConversationOrderBySequenceNumberDesc(
                        conversation,
                        PageRequest.of(0, maxHistoryMessages)
                )
        );

        // Newest-first from the query; restore chronological order.
        Collections.reverse(recentMessages);

        // A trimmed window must not start with an assistant reply whose question was cut off.
        if (!recentMessages.isEmpty()
                && recentMessages.get(0).getRole() == MessageRole.ASSISTANT) {
            recentMessages.remove(0);
        }

        return recentMessages;
    }

    @Override
    public void saveMessage(
            AiConversationEntity conversation,
            MessageRole role,
            String content
    ) {
        saveMessage(conversation, role, content, null);
    }

    @Override
    public void saveMessage(
            AiConversationEntity conversation,
            MessageRole role,
            String content,
            String actionMetadata
    ) {

        long nextSequence =
                messageRepository.findMaxSequenceNumber(conversation) + 1;

        messageRepository.save(
                AiMessageEntity.builder()
                        .conversation(conversation)
                        .role(role)
                        .content(content)
                        .sequenceNumber(nextSequence)
                        .actionMetadata(actionMetadata)
                        .build()
        );
    }
}