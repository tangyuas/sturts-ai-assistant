package com.example.leaningassistent.domain;

import java.util.List;

public record QuizSet(
        String id,
        String topic,
        String difficulty,
        List<QuizQuestion> questions,
        long createdAt
) {
}
