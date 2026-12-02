package com.example.learningassistant.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.learningassistant.domain.StudyPlan;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class PlanRepository {

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public PlanRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public void save(StudyPlan plan) {
        jdbc.update("INSERT INTO study_plan (id, goal, level, weekly_hours, weeks, plan_json, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                plan.getId(), plan.getGoal(), plan.getLevel(), plan.getWeeklyHours(), plan.getWeeks(),
                write(plan), plan.getCreatedAt());
    }

    public Optional<StudyPlan> find(String id) {
        List<String> rows = jdbc.query(
                "SELECT plan_json FROM study_plan WHERE id = ?",
                (rs, rowNum) -> rs.getString("plan_json"), id);
        return rows.isEmpty() ? Optional.<StudyPlan>empty() : Optional.of(read(rows.get(0)));
    }

    public List<StudyPlan> recent(int limit) {
        return jdbc.query(
                        "SELECT plan_json FROM study_plan ORDER BY created_at DESC LIMIT ?",
                        (rs, rowNum) -> rs.getString("plan_json"), limit)
                .stream()
                .map(this::read)
                .collect(Collectors.toList());
    }

    public int count() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM study_plan", Integer.class);
        return count == null ? 0 : count;
    }

    private String write(StudyPlan plan) {
        try {
            return json.writeValueAsString(plan);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("学习计划序列化失败", ex);
        }
    }

    private StudyPlan read(String raw) {
        try {
            return json.readValue(raw, StudyPlan.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("学习计划反序列化失败", ex);
        }
    }
}
