package com.example.leaningassistent.domain;

import java.util.List;

public record QuizResult(
        String id,
        String topic,
        String difficulty,
        int total,
        int correct,
        int score,
        List<QuestionReview> reviews,
        long createdAt
) {
}
