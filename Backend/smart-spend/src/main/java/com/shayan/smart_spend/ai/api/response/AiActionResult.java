package com.shayan.smart_spend.ai.api.response;

import com.shayan.smart_spend.ai.entity.AiActionStatus;

public record AiActionResult(
        AiActionStatus status,
        String message,
        Object data
) {
}