package com.shayan.smart_spend.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for the SmartSpend AI client.
 */
@Configuration
public class AiConfig {

    /**
     * Creates the ChatClient used to communicate with the configured
     * AI model.
     *
     * @param chatModel configured Spring AI chat model
     * @return configured ChatClient
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}