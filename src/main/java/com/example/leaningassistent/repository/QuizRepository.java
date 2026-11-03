package com.example.leaningassistent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.leaningassistent.domain.QuizQuestion;
import com.example.leaningassistent.domain.QuizSet;
import com.example.leaningassistent.domain.TopicMastery;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Repository
public class QuizRepository {

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public QuizRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public void saveSet(QuizSet set) {
        jdbc.update("""
                INSERT INTO quiz_set (id, topic, difficulty, questions_json, created_at)
                VALUES (?, ?, ?, ?, ?)
                """, set.id(), set.topic(), set.difficulty(), json.writeValueAsString(set.questions()),
                set.createdAt());
        // 仅保留最近一天的题集，避免演示库无限增长。
        jdbc.update("DELETE FROM quiz_set WHERE created_at < ?", set.createdAt() - 86_400_000L);
    }

    public Optional<QuizSet> findSet(String id) {
        return jdbc.query("""
                        SELECT id, topic, difficulty, questions_json, created_at
                          FROM quiz_set WHERE id = ?
                        """, (rs, rowNum) -> new QuizSet(
                        rs.getString("id"),
                        rs.getString("topic"),
                        rs.getString("difficulty"),
                        json.readValue(rs.getString("questions_json"),
                                new TypeReference<List<QuizQuestion>>() {
                                }),
                        rs.getLong("created_at")
                ), id)
                .stream()
                .findFirst();
    }

    public void saveAttempt(String id, String topic, String difficulty, int total, int correct, int score,
                            long createdAt) {
        jdbc.update("""
                INSERT INTO quiz_attempt (id, topic, difficulty, total, correct, score, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, id, topic, difficulty, total, correct, score, createdAt);
    }

    public Accuracy accuracy() {
        return jdbc.queryForObject("""
                SELECT COALESCE(SUM(correct), 0) AS correct, COALESCE(SUM(total), 0) AS total
                  FROM quiz_attempt
                """, (rs, rowNum) -> new Accuracy(rs.getInt("correct"), rs.getInt("total")));
    }

    public void updateTopic(String topic, int score, long now) {
        Integer current = jdbc.query(
                "SELECT mastery FROM topic_progress WHERE topic = ?",
                (rs, rowNum) -> rs.getInt("mastery"), topic
        ).stream().findFirst().orElse(null);

        if (current == null) {
            jdbc.update("""
                    INSERT INTO topic_progress (topic, mastery, interactions, updated_at)
                    VALUES (?, ?, 1, ?)
                    """, topic, score, now);
            return;
        }

        int blended = (int) Math.round(current * 0.6 + score * 0.4);
        jdbc.update("""
                UPDATE topic_progress
                   SET mastery = ?, interactions = interactions + 1, updated_at = ?
                 WHERE topic = ?
                """, blended, now, topic);
    }

    public List<TopicMastery> topTopics(int limit) {
        return jdbc.query("""
                SELECT topic, mastery, interactions
                  FROM topic_progress
                 ORDER BY mastery DESC, interactions DESC
                 LIMIT ?
                """, (rs, rowNum) -> new TopicMastery(
                rs.getString("topic"),
                rs.getInt("mastery"),
                rs.getInt("interactions")
        ), limit);
    }

    public int topicCount() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM topic_progress", Integer.class);
        return count == null ? 0 : count;
    }

    public record Accuracy(int correct, int total) {
        public int percent() {
            return total == 0 ? 0 : (int) Math.round(correct * 100.0 / total);
        }
    }
}
