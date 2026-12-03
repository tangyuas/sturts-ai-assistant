package com.example.learningassistant.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.learningassistant.ai.AiClient;
import com.example.learningassistant.ai.ChatTurn;
import com.example.learningassistant.ai.DemoContent;
import com.example.learningassistant.ai.PromptLibrary;
import com.example.learningassistant.domain.ChatMessage;
import com.example.learningassistant.domain.ChatReply;
import com.example.learningassistant.domain.ChatSession;
import com.example.learningassistant.repository.ProgressRepository;
import com.example.learningassistant.repository.SessionRepository;
import com.example.learningassistant.web.ApiException;
import com.example.learningassistant.web.TimeSupport;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final Set<String> MODES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("tutor", "explain", "plan", "quiz")));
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
        if (message.isEmpty()) {
            throw ApiException.badRequest("先写下你想学的问题吧。");
        }
        if (message.length() > 4000) {
            throw ApiException.badRequest("消息太长了，请控制在 4000 字以内。");
        }

        String mode = normalizeMode(requestedMode);
        long now = time.now();
        ChatSession session = resolveSession(requestedSessionId, mode, message, now);

        sessions.addMessage(session.getId(), "user", message, now);
        sessions.touch(session.getId(), mode, now);

        String reply;
        boolean degraded = false;
        if (ai.isLive()) {
            try {
                reply = ai.complete(PromptLibrary.chatSystem(mode), toTurns(session.getId()), 0.7, 1200);
            } catch (RuntimeException ex) {
                log.warn("AI 对话失败，切换到本地演示回答: {}", ex.getMessage());
                reply = DemoContent.chat(mode, message);
                degraded = true;
            }
        } else {
            reply = DemoContent.chat(mode, message);
        }

        if (reply == null || reply.trim().isEmpty()) {
            reply = DemoContent.chat(mode, message);
            degraded = true;
        }
        if (reply.length() > 16000) {
            reply = reply.substring(0, 16000);
        }

        long answeredAt = time.now();
        sessions.addMessage(session.getId(), "assistant", reply, answeredAt);
        sessions.touch(session.getId(), mode, answeredAt);
        progress.addEvent("chat", topicOf(message), 1, answeredAt);

        return new ChatReply(
                session.getId(),
                session.getTitle(),
                mode,
                reply,
                DemoContent.followUps(mode),
                degraded,
                answeredAt
        );
    }

    public Map<String, Object> history(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw ApiException.badRequest("缺少会话 ID。");
        }
        ChatSession session = sessions.find(sessionId)
                .orElseThrow(() -> ApiException.notFound("这段学习对话不存在或已被清理。"));

        List<Map<String, Object>> messages = new ArrayList<Map<String, Object>>();
        for (ChatMessage message : sessions.allMessages(session.getId())) {
            messages.add(ApiView.message(message, time));
        }

        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("id", session.getId());
        data.put("title", session.getTitle());
        data.put("mode", session.getMode());
        data.put("createdAt", session.getCreatedAt());
        data.put("updatedAt", session.getUpdatedAt());
        data.put("messages", messages);
        return data;
    }

    public List<Map<String, Object>> recentSessions(int limit) {
        return sessions.recent(limit).stream()
                .map(session -> ApiView.sessionSummary(session, time))
                .collect(Collectors.toList());
    }

    private ChatSession resolveSession(String requestedId, String mode, String message, long now) {
        if (requestedId != null && !requestedId.trim().isEmpty()) {
            Optional<ChatSession> existing = sessions.find(requestedId);
            if (existing.isPresent()) {
                return existing.get();
            }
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
                .map(message -> new ChatTurn(message.getRole(), message.getContent()))
                .collect(Collectors.toList());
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
        return title.isEmpty() ? "新的学习对话" : title;
    }

    private static String topicOf(String message) {
        String topic = titleOf(message);
        return topic.length() > 80 ? topic.substring(0, 80) : topic;
    }
}
