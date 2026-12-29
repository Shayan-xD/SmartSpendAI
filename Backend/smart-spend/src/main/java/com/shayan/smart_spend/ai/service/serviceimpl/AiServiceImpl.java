package com.shayan.smart_spend.ai.service.serviceimpl;

import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.entity.enumarated.CurrencyCode;
import com.shayan.smart_spend.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shayan.smart_spend.ai.api.response.AiActionResponse;
import com.shayan.smart_spend.ai.api.response.AiActionResult;
import com.shayan.smart_spend.ai.entity.AiActionStatus;
import com.shayan.smart_spend.ai.entity.AiConversationEntity;
import com.shayan.smart_spend.ai.entity.AiMessageEntity;
import com.shayan.smart_spend.ai.entity.MessageRole;
import com.shayan.smart_spend.ai.prompt.AiReplyMessages;
import com.shayan.smart_spend.ai.prompt.AiResponseSystemPrompt;
import com.shayan.smart_spend.ai.prompt.AiSystemPrompt;
import com.shayan.smart_spend.ai.service.AiActionDispatcher;
import com.shayan.smart_spend.ai.service.AiConversationService;
import com.shayan.smart_spend.ai.service.AiService;
import com.shayan.smart_spend.api.response.TopExpensesResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Implementation of the {@link AiService} interface coordinating the two-stage
 * artificial intelligence processing pipeline for financial management operations.
 *
 * <p>This service manages the end-to-end lifecycle of a user interaction:</p>
 * <ol>
 *     <li>Loads and constructs multi-turn conversation history.</li>
 *     <li>Invokes the primary extraction model to parse user intent into structured JSON.</li>
 *     <li>Dispatches the structured payload to backend business domain services.</li>
 *     <li>Invokes a secondary formatting model to translate backend outputs into human-readable text.</li>
 *     <li>Persists user messages and conversational outcomes for stateful interactions.</li>
 * </ol>
 *
 * @author SmartSpend Engineering
 * @version 2.0
 * @see AiService
 * @see AiActionDispatcher
 * @see AiConversationService
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    /**
     * Time zone used to resolve "today" for the extraction model.
     */
    private static final ZoneId USER_ZONE = ZoneId.of("Asia/Karachi");

    /**
     * Maximum number of list items recorded in action metadata.
     */
    private static final int MAX_METADATA_ITEMS = 10;

    /**
     * Intents answered with a fixed reply from {@link AiReplyMessages}, without any backend action.
     */
    private static final Set<String> FIXED_REPLY_ACTIONS = Set.of("OUT_OF_SCOPE", "GREETING", "THANKS");

    /**
     * Token limit for the response model (reasoning plus the short reply).
     */
    private static final int REPLY_MAX_TOKENS = 1024;

    /**
     * Identifying fields copied from a single backend response record into action metadata.
     * {@code categoryName} is stored as {@code category}.
     */
    private static final List<String> RECORD_METADATA_KEYS = List.of(
            "id", "title", "source", "amount", "monthlyLimit", "targetAmount",
            "currentAmount", "categoryName", "category", "expenseDate", "incomeDate",
            "deadline", "paymentMethod", "month", "year"
    );

    /**
     * Client interface for executing Spring AI chat prompt operations.
     */
    private final ChatClient chatClient;

    /**
     * Object mapper utility for JSON serialization of backend execution results.
     */
    private final ObjectMapper objectMapper;

    /**
     * Central router responsible for delegating structured AI actions to backend services.
     */
    private final AiActionDispatcher aiActionDispatcher;

    /**
     * Service layer managing conversation persistence and retrieval operations.
     */
    private final AiConversationService aiConversationService;

    /**
     * Used to look up the currency the user wants amounts shown in.
     */
    private final UserRepository userRepository;

    /**
     * Processes a user's natural language financial query through a multi-stage AI pipeline.
     *
     * <p>Execution proceeds through extraction, domain service execution, natural language
     * translation, and conversation history persistence.</p>
     *
     * @param userId  the unique identifier of the authenticated user submitting the request
     * @param message the natural-language input query from the user
     * @return a localized, user-friendly natural-language response describing the operation outcome,
     *         or a short error message if extraction or result serialization fails
     */
    @Override

    public String process(Long userId, String message) {

        /*
         * STEP 1: Load or initialize active conversation session.
         */
        AiConversationEntity conversation =
                aiConversationService.getOrCreateConversation(userId);

        /*
         * STEP 2: Fetch the recent message window to maintain conversational state.
         */
        List<AiMessageEntity> history =
                aiConversationService.getRecentMessages(conversation);

        /*
         * STEP 3: Map persisted entities into Spring AI message primitives.
         * Assistant messages with action metadata get a trailing [Context: ...] line
         * so the extraction model can resolve references such as "change that".
         */
        List<Message> conversationMessages = new ArrayList<>();
        for (AiMessageEntity historyMessage : history) {
            if (historyMessage.getRole() == MessageRole.USER) {
                conversationMessages.add(new UserMessage(historyMessage.getContent()));
            } else if (historyMessage.getRole() == MessageRole.ASSISTANT) {
                conversationMessages.add(new AssistantMessage(
                        historyMessage.getContent()
                                + formatContextLine(historyMessage.getActionMetadata())
                ));
            }
        }
        conversationMessages.add(new UserMessage(message));

        /*
         * STEP 4: Inject current contextual temporal state into system prompt templates.
         */
        String systemPrompt = AiSystemPrompt.SYSTEM_PROMPT
                .replace("{{CURRENT_DATE}}", LocalDate.now(USER_ZONE).toString());

        /*
         * STEP 5 & 6: Execute intent extraction model with structured output enforcement.
         * Using entity mapping eliminates manual string parsing and handles markdown wrappers.
         */
        AiActionResponse aiActionResponse;
        try {
            aiActionResponse = chatClient
                    .prompt()
                    .system(systemPrompt)
                    .messages(conversationMessages)
                    .call()
                    .entity(AiActionResponse.class);
        } catch (Exception e) {
            log.error("Failed to extract structured JSON from prompt for user ID {}: {}", userId, e.toString());
            return "I couldn't understand that request. Please try rephrasing it.";
        }

        // Null-safe extraction for the action string and reply language
        String actionName = (aiActionResponse != null && aiActionResponse.action() != null)
                ? aiActionResponse.action().trim().toUpperCase(Locale.ROOT)
                : "UNKNOWN";
        String language = AiReplyMessages.normalizeLanguage(
                aiActionResponse != null ? aiActionResponse.language() : null);

        /*
         * STEP 6b: Out-of-scope messages, greetings and thanks get a fixed reply.
         * No backend action and no second model call.
         */
        if (FIXED_REPLY_ACTIONS.contains(actionName)) {
            String reply = AiReplyMessages.get(actionName, language);
            aiConversationService.saveMessage(conversation, MessageRole.USER, message);
            aiConversationService.saveMessage(conversation, MessageRole.ASSISTANT, reply, null);
            return reply;
        }

        /*
         * STEP 7: Route structured command payload to target domain handlers.
         */
        AiActionResult actionResult =
                aiActionDispatcher.dispatch(userId, aiActionResponse);

        CurrencyCode currency = userRepository.findById(userId)
                .map(UserEntity::getCurrency)
                .orElse(CurrencyCode.PKR);

        /*
         * STEP 8: Simple create/update/delete successes are confirmed in code.
         */
        String finalResponse = actionResult.status() == AiActionStatus.SUCCESS
                ? AiReplyMessages.confirmation(actionName, actionResult.data(), language, currency)
                : null;
        String actionMetadata = null;

        if (finalResponse != null) {
            actionMetadata = buildActionMetadata(actionName, actionResult);
        } else {
            /*
             * STEP 9: Construct contextual payload for response formulation model.
             */
            String responseContext = null;
            try {
                responseContext = """
                        User's latest message:
                        %s

                        Reply language:
                        %s

                        Backend action:
                        %s

                        Backend result:
                        %s
                        """.formatted(
                        message,
                        language,
                        actionName,
                        // Dates as ISO strings (YYYY-MM-DD) instead of the shared mapper's timestamp arrays
                        objectMapper.writer()
                                .without(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                                .writeValueAsString(actionResult)
                );
            } catch (JsonProcessingException e) {
                // Logged once without the stack trace; the user gets a short message instead of a 500.
                log.error("Failed to serialize backend result for action {} (user ID {}): {}",
                        actionName, userId, e.getOriginalMessage());
            }

            /*
             * STEP 10: Generate user-facing natural language response based on backend truth.
             */
            if (responseContext == null) {
                finalResponse = AiReplyMessages.get("ACTION_FAILED", language);
            } else {
                /*
                 * STEP 10b: Capture what actually happened (action, status, affected record)
                 * so later turns can refer back to it.
                 */
                actionMetadata = buildActionMetadata(actionName, actionResult);

                try {
                    finalResponse = chatClient
                            .prompt()
                            .system(AiResponseSystemPrompt.PROMPT.replace("Rs. ", currency.getPrefix()))
                            .user(responseContext)
                            // Includes the model's reasoning tokens, so keep reasoning effort low
                            .options(OpenAiChatOptions.builder()
                                    .maxCompletionTokens(REPLY_MAX_TOKENS)
                                    .reasoningEffort("low"))
                            .call()
                            .content();
                } catch (Exception e) {
                    // The backend action has already run; still answer and save the turn.
                    log.error("Response model failed for user ID {}; falling back to backend message: {}",
                            userId, e.toString());
                }
                if (finalResponse == null || finalResponse.isBlank()) {
                    finalResponse = actionResult.message();
                }
            }
        }

        /*
         * STEP 10 & 11: Persist conversation turn upon successful processing cycle.
         */
        aiConversationService.saveMessage(conversation, MessageRole.USER, message);
        aiConversationService.saveMessage(conversation, MessageRole.ASSISTANT, finalResponse, actionMetadata);

        /*
         * STEP 12: Return finalized natural-language string to controller layer.
         */
        return finalResponse;
    }

    /**
     * Builds a compact JSON description of a dispatched action from the fields
     * actually present in the {@link AiActionResult}.
     *
     * <ul>
     *     <li>Always: {@code action} and {@code status}.</li>
     *     <li>Delete actions: nothing else (the record no longer exists).</li>
     *     <li>Single record: identifying fields such as {@code id}, {@code title},
     *         {@code source}, amounts, {@code category}, dates, {@code paymentMethod},
     *         {@code month}/{@code year} — enough to issue a full UPDATE_* action.
     *         Notes and other free text are left out.</li>
     *     <li>List: {@code count} plus up to {@value #MAX_METADATA_ITEMS} items as
     *         {@code {id, title}} ({@code source} for incomes, {@code category} for budgets).</li>
     * </ul>
     *
     * @param actionName   action selected by the extraction model
     * @param actionResult backend result returned by the dispatcher
     * @return JSON string, or {@code null} if it cannot be built
     */
    private String buildActionMetadata(String actionName, AiActionResult actionResult) {
        try {
            Map<String, Object> metadata = new LinkedHashMap<>();
            metadata.put("action", actionName);
            metadata.put("status", actionResult.status());

            // Top expenses are recorded like any other list so later turns can refer to them by ID
            Object data = actionResult.data() instanceof TopExpensesResponse topExpenses
                    ? topExpenses.expenses()
                    : actionResult.data();
            boolean isDelete = actionName.trim().toUpperCase().startsWith("DELETE_");

            if (!isDelete && data instanceof List<?> items) {
                metadata.put("count", items.size());
                List<Map<String, Object>> summaries = new ArrayList<>();
                for (Object item : items.stream().limit(MAX_METADATA_ITEMS).toList()) {
                    Map<String, Object> fields = toFieldMap(item);
                    Map<String, Object> summary = new LinkedHashMap<>();
                    Object id = fields.containsKey("id") ? fields.get("id") : fields.get("goalId");
                    if (id == null) {
                        continue;
                    }
                    summary.put("id", id);
                    for (String labelKey : List.of("title", "source", "categoryName")) {
                        if (fields.get(labelKey) != null) {
                            summary.put(labelKey.equals("categoryName") ? "category" : labelKey, fields.get(labelKey));
                            break;
                        }
                    }
                    summaries.add(summary);
                }
                if (!summaries.isEmpty()) {
                    metadata.put("items", summaries);
                }
            } else if (!isDelete && data != null) {
                Map<String, Object> fields = toFieldMap(data);
                for (String key : RECORD_METADATA_KEYS) {
                    if (fields.get(key) != null) {
                        metadata.put(key.equals("categoryName") ? "category" : key, fields.get(key));
                    }
                }
            }

            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            log.warn("Could not build action metadata for action {}: {}", actionName, e.toString());
            return null;
        }
    }

    /**
     * Converts a backend response record into a field map.
     * Dates are written as ISO strings (e.g. 2026-10-15) rather than the
     * shared mapper's default timestamp arrays.
     */
    private Map<String, Object> toFieldMap(Object value) throws JsonProcessingException {
        String json = objectMapper.writer()
                .without(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .writeValueAsString(value);
        return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
    }

    /**
     * Renders stored action metadata as a trailing context line for the extraction
     * model, e.g. {@code [Context: action=CREATE_EXPENSE, status=SUCCESS, id=42, title=Pizza]}.
     *
     * @param actionMetadata stored JSON, may be {@code null} for older messages
     * @return the context line prefixed with a newline, or an empty string
     */
    private String formatContextLine(String actionMetadata) {
        if (actionMetadata == null || actionMetadata.isBlank()) {
            return "";
        }
        try {
            Map<String, Object> metadata = objectMapper.readValue(
                    actionMetadata,
                    new TypeReference<LinkedHashMap<String, Object>>() {}
            );
            StringJoiner context = new StringJoiner(", ", "\n[Context: ", "]");
            metadata.forEach((key, value) -> {
                if (value instanceof List<?> items) {
                    StringJoiner itemList = new StringJoiner(", ", "[", "]");
                    for (Object item : items) {
                        if (item instanceof Map<?, ?> summary) {
                            StringJoiner itemFields = new StringJoiner(":");
                            summary.values().forEach(field -> itemFields.add(String.valueOf(field)));
                            itemList.add(itemFields.toString());
                        }
                    }
                    context.add(key + "=" + itemList);
                } else {
                    context.add(key + "=" + value);
                }
            });
            return context.toString();
        } catch (Exception e) {
            log.warn("Ignoring unreadable action metadata: {}", actionMetadata, e);
            return "";
        }
    }
}