package com.example.leaningassistent.domain;

public record ChatMessage(
        long id,
        String sessionId,
        String role,
        String content,
        long createdAt
) {
}
