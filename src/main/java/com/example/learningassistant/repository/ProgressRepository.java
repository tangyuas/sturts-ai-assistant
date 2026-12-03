package com.example.learningassistant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.learningassistant.domain.ActivityItem;

@Repository
public class ProgressRepository {

    private final JdbcTemplate jdbc;

    public ProgressRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void addEvent(String kind, String topic, int minutes, long now) {
        jdbc.update("INSERT INTO learning_event (kind, topic, minutes, created_at) VALUES (?, ?, ?, ?)",
                kind, topic, Math.max(1, minutes), now);
    }

    public List<ActivityItem> eventsSince(long fromMillis) {
        return jdbc.query(
                "SELECT kind, topic, minutes, created_at FROM learning_event "
                        + "WHERE created_at >= ? ORDER BY created_at DESC",
                (rs, rowNum) -> new ActivityItem(
                        rs.getString("kind"),
                        rs.getString("topic"),
                        rs.getInt("minutes"),
                        rs.getLong("created_at")
                ), fromMillis);
    }

    public List<ActivityItem> recentEvents(int limit) {
        return jdbc.query(
                "SELECT kind, topic, minutes, created_at FROM learning_event "
                        + "ORDER BY created_at DESC LIMIT ?",
                (rs, rowNum) -> new ActivityItem(
                        rs.getString("kind"),
                        rs.getString("topic"),
                        rs.getInt("minutes"),
                        rs.getLong("created_at")
                ), limit);
    }

    public int totalMinutes() {
        Integer total = jdbc.queryForObject(
                "SELECT COALESCE(SUM(minutes), 0) FROM learning_event", Integer.class);
        return total == null ? 0 : total;
    }
}
