package com.example.learningassistant.domain;

import java.util.List;

/** 学习路线中的一个周阶段。 */
public class Milestone {

    private int week;
    private String title;
    private String focus;
    private List<String> outcomes;
    private List<String> practice;

    public Milestone() {
    }

    public Milestone(int week, String title, String focus, List<String> outcomes, List<String> practice) {
        this.week = week;
        this.title = title;
        this.focus = focus;
        this.outcomes = outcomes;
        this.practice = practice;
    }

    public int getWeek() {
        return week;
    }

    public void setWeek(int week) {
        this.week = week;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFocus() {
        return focus;
    }

    public void setFocus(String focus) {
        this.focus = focus;
    }

    public List<String> getOutcomes() {
        return outcomes;
    }

    public void setOutcomes(List<String> outcomes) {
        this.outcomes = outcomes;
    }

    public List<String> getPractice() {
        return practice;
    }

    public void setPractice(List<String> practice) {
        this.practice = practice;
    }
}
