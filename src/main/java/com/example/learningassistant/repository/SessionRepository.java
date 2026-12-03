package com.example.learningassistant.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.example.learningassistant.domain.ChatMessage;
import com.example.learningassistant.domain.ChatSession;
import com.example.learningassistant.domain.SessionSummary;

@Repository
public class SessionRepository {

    private static final RowMapper<ChatSession> SESSION_MAPPER = (rs, rowNum) -> new ChatSession(
            rs.getString("id"),
            rs.getString("title"),
            rs.getString("mode"),
            rs.getLong("created_at"),
            rs.getLong("updated_at")
    );

    private static final RowMapper<ChatMessage> MESSAGE_MAPPER = (rs, rowNum) -> new ChatMessage(
            rs.getLong("id"),
            rs.getString("session_id"),
            rs.getString("role"),
            rs.getString("content"),
            rs.getLong("created_at")
    );

    private final JdbcTemplate jdbc;

    public SessionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void create(ChatSession session) {
        jdbc.update("INSERT INTO chat_session (id, title, mode, created_at, updated_at) "
                        + "VALUES (?, ?, ?, ?, ?)",
                session.getId(), session.getTitle(), session.getMode(),
                session.getCreatedAt(), session.getUpdatedAt());
    }

    public Optional<ChatSession> find(String id) {
        List<ChatSession> sessions = jdbc.query(
                "SELECT id, title, mode, created_at, updated_at FROM chat_session WHERE id = ?",
                SESSION_MAPPER, id);
        return sessions.isEmpty() ? Optional.<ChatSession>empty() : Optional.of(sessions.get(0));
    }

    public List<SessionSummary> recent(int limit) {
        return jdbc.query(
                "SELECT s.id, s.title, s.mode, s.updated_at, "
                        + "(SELECT m.content FROM chat_message m "
                        + " WHERE m.session_id = s.id ORDER BY m.id DESC LIMIT 1) AS preview "
                        + "FROM chat_session s ORDER BY s.updated_at DESC LIMIT ?",
                (rs, rowNum) -> new SessionSummary(
                        rs.getString("id"),
                        rs.getString("title"),
                        rs.getString("mode"),
                        cleanPreview(rs.getString("preview")),
                        rs.getLong("updated_at")
                ), limit);
    }

    public void touch(String id, String mode, long now) {
        jdbc.update("UPDATE chat_session SET mode = ?, updated_at = ? WHERE id = ?", mode, now, id);
    }

    public void addMessage(String sessionId, String role, String content, long createdAt) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO chat_message (session_id, role, content, created_at) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, sessionId);
            ps.setString(2, role);
            ps.setString(3, content);
            ps.setLong(4, createdAt);
            return ps;
        }, keys);
    }

    public List<ChatMessage> recentMessages(String sessionId, int limit) {
        return jdbc.query(
                "SELECT id, session_id, role, content, created_at FROM ("
                        + "  SELECT id, session_id, role, content, created_at"
                        + "    FROM chat_message"
                        + "   WHERE session_id = ?"
                        + "   ORDER BY id DESC"
                        + "   LIMIT ?"
                        + ") t ORDER BY id ASC",
                MESSAGE_MAPPER, sessionId, limit);
    }

    public List<ChatMessage> allMessages(String sessionId) {
        return jdbc.query(
                "SELECT id, session_id, role, content, created_at FROM chat_message "
                        + "WHERE session_id = ? ORDER BY id ASC",
                MESSAGE_MAPPER, sessionId);
    }

    public int count() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM chat_session", Integer.class);
        return count == null ? 0 : count;
    }

    private static String cleanPreview(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.replace("```", " ")
                .replaceAll("[#>*_`\\[\\]]", "")
                .replaceAll("\\s+", " ")
                .trim();
        if (text.length() > 86) {
            text = text.substring(0, 86) + "…";
        }
        return text;
    }
}
