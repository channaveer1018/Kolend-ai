package com.example.kolend_ai.chat.dto;

import java.time.Instant;

public record ChatResponse(
        String id,
        String conversationId,
        String role,
        String content,
        Instant createdAt
) {}