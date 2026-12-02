package com.example.learningassistant.domain;

import java.util.List;

/** 一次测验的判分结果。 */
public class QuizResult {

    private String id;
    private String topic;
    private String difficulty;
    private int total;
    private int correct;
    private int score;
    private List<QuestionReview> reviews;
    private long createdAt;

    public QuizResult() {
    }

    public QuizResult(String id, String topic, String difficulty, int total, int correct, int score,
                      List<QuestionReview> reviews, long createdAt) {
        this.id = id;
        this.topic = topic;
        this.difficulty = difficulty;
        this.total = total;
        this.correct = correct;
        this.score = score;
        this.reviews = reviews;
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

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getCorrect() {
        return correct;
    }

    public void setCorrect(int correct) {
        this.correct = correct;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<QuestionReview> getReviews() {
        return reviews;
    }

    public void setReviews(List<QuestionReview> reviews) {
        this.reviews = reviews;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
