package com.example.learningassistant.domain;

import java.util.List;

/** 生成后、尚未作答的题集。 */
public class QuizSet {

    private String id;
    private String topic;
    private String difficulty;
    private List<QuizQuestion> questions;
    private long createdAt;

    public QuizSet() {
    }

    public QuizSet(String id, String topic, String difficulty, List<QuizQuestion> questions, long createdAt) {
        this.id = id;
        this.topic = topic;
        this.difficulty = difficulty;
        this.questions = questions;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuizQuestion> questions) {
        this.questions = questions;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
