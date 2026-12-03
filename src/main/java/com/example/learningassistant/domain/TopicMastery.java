package com.example.learningassistant.domain;

/** 主题掌握度。 */
public class TopicMastery {

    private String topic;
    private int mastery;
    private int interactions;

    public TopicMastery() {
    }

    public TopicMastery(String topic, int mastery, int interactions) {
        this.topic = topic;
        this.mastery = mastery;
        this.interactions = interactions;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getMastery() {
        return mastery;
    }

    public void setMastery(int mastery) {
        this.mastery = mastery;
    }

    public int getInteractions() {
        return interactions;
    }

    public void setInteractions(int interactions) {
        this.interactions = interactions;
    }
}
