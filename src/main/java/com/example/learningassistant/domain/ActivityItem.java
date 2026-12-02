package com.example.learningassistant.domain;

/** 最近学习活动。 */
public class ActivityItem {

    private String kind;
    private String topic;
    private int minutes;
    private long createdAt;

    public ActivityItem() {
    }

    public ActivityItem(String kind, String topic, int minutes, long createdAt) {
        this.kind = kind;
        this.topic = topic;
        this.minutes = minutes;
        this.createdAt = createdAt;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
