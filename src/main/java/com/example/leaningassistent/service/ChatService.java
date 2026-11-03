package com.example.leaningassistent.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.leaningassistent.ai.AiClient;
import com.example.leaningassistent.ai.ChatTurn;
import com.example.leaningassistent.ai.DemoContent;
import com.example.leaningassistent.ai.PromptLibrary;
import com.example.leaningassistent.domain.ChatMessage;
import com.example.leaningassistent.domain.ChatReply;
import com.example.leaningassistent.domain.ChatSession;
import com.example.leaningassistent.repository.ProgressRepository;
import com.example.leaningassistent.repository.SessionRepository;
import com.example.leaningassistent.web.ApiException;
import com.example.leaningassistent.web.TimeSupport;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final Set<String> MODES = Set.of("tutor", "explain", "plan", "quiz");
    private static final int HISTORY_TURNS = 12;

    private final SessionRepository sessions;
    private final ProgressRepository progress;
    private final AiClient ai;
    private final TimeSupport time;

    public ChatService(SessionRepository sessions, ProgressRepository progress, AiClient ai, TimeSupport time) {
        this.sessions = sessions;
        this.progress = progress;
        this.ai = ai;
        this.time = time;
    }

    public ChatReply chat(String requestedSessionId, String requestedMode, String rawMessage) {
        String message = rawMessage == null ? "" : rawMessage.trim();
        if (message.isBlank()) {
            throw ApiException.badRequest("先写下你想学的问题吧。");
        }
        if (message.length() > 4000) {
            throw ApiException.badRequest("消息太长了，请控制在 4000 字以内。");
        }

        String mode = normalizeMode(requestedMode);
        long now = time.now();
        ChatSession session = resolveSession(requestedSessionId, mode, message, now);

        sessions.addMessage(session.id(), "user", message, now);
        sessions.touch(session.id(), mode, now);

        String reply;
        boolean degraded = false;
        if (ai.isLive()) {
            try {
                reply = ai.complete(PromptLibrary.chatSystem(mode), toTurns(session.id()), 0.7, 1200);
            } catch (RuntimeException ex) {
                log.warn("AI 对话失败，切换到本地演示回答: {}", ex.getMessage());
                reply = DemoContent.chat(mode, message);
                degraded = true;
            }
        } else {
            reply = DemoContent.chat(mode, message);
        }

        if (reply == null || reply.isBlank()) {
            reply = DemoContent.chat(mode, message);
            degraded = true;
        }
        if (reply.length() > 16_000) {
            reply = reply.substring(0, 16_000);
        }

        long answeredAt = time.now();
        sessions.addMessage(session.id(), "assistant", reply, answeredAt);
        sessions.touch(session.id(), mode, answeredAt);
        progress.addEvent("chat", topicOf(message), 1, answeredAt);

        return new ChatReply(
                session.id(),
                session.title(),
                mode,
                reply,
                DemoContent.followUps(mode),
                degraded,
                answeredAt
        );
    }

    public Map<String, Object> history(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw ApiException.badRequest("缺少会话 ID。");
        }
        ChatSession session = sessions.find(sessionId)
                .orElseThrow(() -> ApiException.notFound("这段学习对话不存在或已被清理。"));

        List<Map<String, Object>> messages = new ArrayList<>();
        for (ChatMessage message : sessions.allMessages(session.id())) {
            messages.add(ApiView.message(message, time));
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", session.id());
        data.put("title", session.title());
        data.put("mode", session.mode());
        data.put("createdAt", session.createdAt());
        data.put("updatedAt", session.updatedAt());
        data.put("messages", messages);
        return data;
    }

    public List<Map<String, Object>> recentSessions(int limit) {
        return sessions.recent(limit).stream()
                .map(session -> ApiView.sessionSummary(session, time))
                .toList();
    }

    private ChatSession resolveSession(String requestedId, String mode, String message, long now) {
        if (requestedId != null && !requestedId.isBlank()) {
            return sessions.find(requestedId)
                    .orElseGet(() -> createSession(mode, message, now));
        }
        return createSession(mode, message, now);
    }

    private ChatSession createSession(String mode, String message, long now) {
        ChatSession session = new ChatSession(
                UUID.randomUUID().toString(),
                titleOf(message),
                mode,
                now,
                now
        );
        sessions.create(session);
        return session;
    }

    private List<ChatTurn> toTurns(String sessionId) {
        return sessions.recentMessages(sessionId, HISTORY_TURNS).stream()
                .map(message -> new ChatTurn(message.role(), message.content()))
                .toList();
    }

    private static String normalizeMode(String mode) {
        if (mode == null) {
            return "tutor";
        }
        String normalized = mode.toLowerCase(Locale.ROOT);
        return MODES.contains(normalized) ? normalized : "tutor";
    }

    private static String titleOf(String message) {
        String title = message.replaceAll("\\s+", " ").trim();
        if (title.length() > 34) {
            title = title.substring(0, 34) + "…";
        }
        return title.isBlank() ? "新的学习对话" : title;
    }

    private static String topicOf(String message) {
        String topic = titleOf(message);
        return topic.length() > 80 ? topic.substring(0, 80) : topic;
    }
}
