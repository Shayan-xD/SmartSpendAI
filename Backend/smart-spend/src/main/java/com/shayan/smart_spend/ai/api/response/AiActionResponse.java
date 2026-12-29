package com.shayan.smart_spend.ai.api.response;

import java.util.Map;

/**
 * Represents a structured action returned by the AI.
 *
 * @param action action that the backend should perform
 * @param data action-specific data required to perform the action
 * @param language language the user wrote in: "en" or "roman_ur"
 */
public record AiActionResponse(
        String action,
        Map<String, Object> data,
        String language
) {
}
