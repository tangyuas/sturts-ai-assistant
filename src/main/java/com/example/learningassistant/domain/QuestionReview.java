package com.example.learningassistant.domain;

import java.util.List;

/** 判分后的逐题回顾。 */
public class QuestionReview {

    private int index;
    private String question;
    private List<String> options;
    private int selectedIndex;
    private int correctIndex;
    private boolean correct;
    private String explanation;

    public QuestionReview() {
    }

    public QuestionReview(int index, String question, List<String> options, int selectedIndex,
                          int correctIndex, boolean correct, String explanation) {
        this.index = index;
        this.question = question;
        this.options = options;
        this.selectedIndex = selectedIndex;
        this.correctIndex = correctIndex;
        this.correct = correct;
        this.explanation = explanation;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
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

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int selectedIndex) {
        this.selectedIndex = selectedIndex;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public void setCorrectIndex(int correctIndex) {
        this.correctIndex = correctIndex;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
