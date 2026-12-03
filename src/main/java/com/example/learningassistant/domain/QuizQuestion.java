package com.example.learningassistant.domain;

import java.util.List;

/** 一道单项选择题。 */
public class QuizQuestion {

    private String question;
    private List<String> options;
    private int answerIndex;
    private String explanation;

    public QuizQuestion() {
    }

    public QuizQuestion(String question, List<String> options, int answerIndex, String explanation) {
        this.question = question;
        this.options = options;
        this.answerIndex = answerIndex;
        this.explanation = explanation;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getAnswerIndex() {
        return answerIndex;
    }

    public void setAnswerIndex(int answerIndex) {
        this.answerIndex = answerIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
