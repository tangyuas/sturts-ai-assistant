package com.example.leaningassistent.domain;

import java.util.List;

public record ChatReply(
        String sessionId,
        String sessionTitle,
        String mode,
        String reply,
        List<String> followUps,
        boolean degraded,
        long createdAt
) {
}
