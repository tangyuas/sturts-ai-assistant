package com.example.leaningassistent.domain;

import java.util.List;

public record QuestionReview(
        int index,
        String question,
        List<String> options,
        int selectedIndex,
        int correctIndex,
        boolean correct,
        String explanation
) {
}
