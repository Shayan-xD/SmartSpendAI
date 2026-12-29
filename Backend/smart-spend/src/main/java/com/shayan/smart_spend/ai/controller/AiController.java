package com.shayan.smart_spend.ai.controller;

import com.shayan.smart_spend.ai.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    /**
     * Processes a user's natural-language financial request.
     *
     * @param message user's financial request
     * @param jwt authenticated user's JWT
     * @return result of the executed AI action
     */
    @GetMapping("/chat")
    public ResponseEntity<?> chat(
            @RequestParam String message,
            @AuthenticationPrincipal Jwt jwt
    ) {

        String userId = jwt.getSubject();
        String email = jwt.getClaim("email");

        log.info(
                "AI request received from userId: {} | email: {} | message: {}",
                userId,
                email,
                message
        );

        Object response = aiService.process(
                Long.valueOf(userId),
                message
        );

        return ResponseEntity.ok(response);
    }
}