package com.example.learningassistant.domain;

import java.util.List;

/** 一份完整学习路线。 */
public class StudyPlan {

    private String id;
    private String goal;
    private String level;
    private int weeklyHours;
    private int weeks;
    private String overview;
    private List<Milestone> milestones;
    private List<String> tips;
    private String source;
    private long createdAt;

    public StudyPlan() {
    }

    public StudyPlan(String id, String goal, String level, int weeklyHours, int weeks, String overview,
                     List<Milestone> milestones, List<String> tips, String source, long createdAt) {
        this.id = id;
        this.goal = goal;
        this.level = level;
        this.weeklyHours = weeklyHours;
        this.weeks = weeks;
        this.overview = overview;
        this.milestones = milestones;
        this.tips = tips;
        this.source = source;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getWeeklyHours() {
        return weeklyHours;
    }

    public void setWeeklyHours(int weeklyHours) {
        this.weeklyHours = weeklyHours;
    }

    public int getWeeks() {
        return weeks;
    }

    public void setWeeks(int weeks) {
        this.weeks = weeks;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public List<Milestone> getMilestones() {
        return milestones;
    }

    public void setMilestones(List<Milestone> milestones) {
        this.milestones = milestones;
    }

    public List<String> getTips() {
        return tips;
    }

    public void setTips(List<String> tips) {
        this.tips = tips;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
