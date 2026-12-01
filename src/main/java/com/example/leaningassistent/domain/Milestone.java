package com.example.leaningassistent.domain;

import java.util.List;

public record Milestone(
        int week,
        String title,
        String focus,
        List<String> outcomes,
        List<String> practice
) {
}
