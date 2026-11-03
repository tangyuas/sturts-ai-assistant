package com.example.leaningassistent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.leaningassistent.domain.StudyPlan;

import tools.jackson.databind.ObjectMapper;

@Repository
public class PlanRepository {

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public PlanRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public void save(StudyPlan plan) {
        jdbc.update("""
                INSERT INTO study_plan (id, goal, level, weekly_hours, weeks, plan_json, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, plan.id(), plan.goal(), plan.level(), plan.weeklyHours(), plan.weeks(),
                json.writeValueAsString(plan), plan.createdAt());
    }

    public Optional<StudyPlan> find(String id) {
        return jdbc.query("SELECT plan_json FROM study_plan WHERE id = ?",
                        (rs, rowNum) -> rs.getString("plan_json"), id)
                .stream()
                .findFirst()
                .map(this::read);
    }

    public List<StudyPlan> recent(int limit) {
        return jdbc.query("SELECT plan_json FROM study_plan ORDER BY created_at DESC LIMIT ?",
                (rs, rowNum) -> rs.getString("plan_json"), limit)
                .stream()
                .map(this::read)
                .toList();
    }

    public int count() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM study_plan", Integer.class);
        return count == null ? 0 : count;
    }

    private StudyPlan read(String raw) {
        return json.readValue(raw, StudyPlan.class);
    }
}
