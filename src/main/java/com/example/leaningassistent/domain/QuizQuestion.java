package com.example.leaningassistent.domain;

import java.util.List;

public record QuizQuestion(
        String question,
        List<String> options,
        int answerIndex,
        String explanation
) {
}
