package com.example.leaningassistent.domain;

public record SessionSummary(
        String id,
        String title,
        String mode,
        String preview,
        long updatedAt
) {
}
