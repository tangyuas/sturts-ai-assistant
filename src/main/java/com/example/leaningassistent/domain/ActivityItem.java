package com.example.leaningassistent.domain;

public record ActivityItem(
        String kind,
        String topic,
        int minutes,
        long createdAt
) {
}
