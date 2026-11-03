package com.example.leaningassistent.domain;

import java.util.List;

public record StudyPlan(
        String id,
        String goal,
        String level,
        int weeklyHours,
        int weeks,
        String overview,
        List<Milestone> milestones,
        List<String> tips,
        String source,
        long createdAt
) {
}
