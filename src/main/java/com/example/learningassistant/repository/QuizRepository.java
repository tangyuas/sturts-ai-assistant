package com.example.learningassistant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.learningassistant.domain.QuizQuestion;
import com.example.learningassistant.domain.QuizSet;
import com.example.learningassistant.domain.TopicMastery;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class QuizRepository {

    private static final TypeReference<List<QuizQuestion>> QUESTION_LIST =
            new TypeReference<List<QuizQuestion>>() {
            };

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public QuizRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public void saveSet(QuizSet set) {
        jdbc.update("INSERT INTO quiz_set (id, topic, difficulty, questions_json, created_at) "
                        + "VALUES (?, ?, ?, ?, ?)",
                set.getId(), set.getTopic(), set.getDifficulty(), writeQuestions(set.getQuestions()),
                set.getCreatedAt());
        // 仅保留最近一天的题集，避免演示库无限增长。
        jdbc.update("DELETE FROM quiz_set WHERE created_at < ?", set.getCreatedAt() - 86400000L);
    }

    public Optional<QuizSet> findSet(String id) {
        List<QuizSet> sets = jdbc.query(
                "SELECT id, topic, difficulty, questions_json, created_at FROM quiz_set WHERE id = ?",
                (rs, rowNum) -> new QuizSet(
                        rs.getString("id"),
                        rs.getString("topic"),
                        rs.getString("difficulty"),
                        readQuestions(rs.getString("questions_json")),
                        rs.getLong("created_at")
                ), id);
        return sets.isEmpty() ? Optional.<QuizSet>empty() : Optional.of(sets.get(0));
    }

    public void saveAttempt(String id, String topic, String difficulty, int total, int correct, int score,
                            long createdAt) {
        jdbc.update("INSERT INTO quiz_attempt (id, topic, difficulty, total, correct, score, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                id, topic, difficulty, total, correct, score, createdAt);
    }

    public Accuracy accuracy() {
        Accuracy accuracy = jdbc.queryForObject(
                "SELECT COALESCE(SUM(correct), 0) AS correct, COALESCE(SUM(total), 0) AS total "
                        + "FROM quiz_attempt",
                (rs, rowNum) -> new Accuracy(rs.getInt("correct"), rs.getInt("total")));
        return accuracy == null ? new Accuracy(0, 0) : accuracy;
    }

    public void updateTopic(String topic, int score, long now) {
        List<Integer> currentRows = jdbc.query(
                "SELECT mastery FROM topic_progress WHERE topic = ?",
                (rs, rowNum) -> rs.getInt("mastery"), topic);
        Integer current = currentRows.isEmpty() ? null : currentRows.get(0);

        if (current == null) {
            jdbc.update("INSERT INTO topic_progress (topic, mastery, interactions, updated_at) "
                    + "VALUES (?, ?, 1, ?)", topic, score, now);
            return;
        }

        int blended = (int) Math.round(current * 0.6 + score * 0.4);
        jdbc.update("UPDATE topic_progress SET mastery = ?, interactions = interactions + 1, "
                + "updated_at = ? WHERE topic = ?", blended, now, topic);
    }

    public List<TopicMastery> topTopics(int limit) {
        return jdbc.query(
                "SELECT topic, mastery, interactions FROM topic_progress "
                        + "ORDER BY mastery DESC, interactions DESC LIMIT ?",
                (rs, rowNum) -> new TopicMastery(
                        rs.getString("topic"),
                        rs.getInt("mastery"),
                        rs.getInt("interactions")
                ), limit);
    }

    public int topicCount() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM topic_progress", Integer.class);
        return count == null ? 0 : count;
    }

    private String writeQuestions(List<QuizQuestion> questions) {
        try {
            return json.writeValueAsString(questions);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("题目序列化失败", ex);
        }
    }

    private List<QuizQuestion> readQuestions(String raw) {
        try {
            return json.readValue(raw, QUESTION_LIST);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("题目反序列化失败", ex);
        }
    }

    /** 测验累计正确率。 */
    public static class Accuracy {

        private final int correct;
        private final int total;

        public Accuracy(int correct, int total) {
            this.correct = correct;
            this.total = total;
        }

        public int getCorrect() {
            return correct;
        }

        public int getTotal() {
            return total;
        }

        public int getPercent() {
            return total == 0 ? 0 : (int) Math.round(correct * 100.0 / total);
        }
    }
}
