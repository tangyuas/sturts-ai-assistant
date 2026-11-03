package com.example.leaningassistent.domain;

public record ChatSession(
        String id,
        String title,
        String mode,
        long createdAt,
        long updatedAt
) {
}
