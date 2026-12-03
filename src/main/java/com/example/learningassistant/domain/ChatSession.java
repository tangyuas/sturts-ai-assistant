package com.example.learningassistant.domain;

/** 学习会话。 */
public class ChatSession {

    private String id;
    private String title;
    private String mode;
    private long createdAt;
    private long updatedAt;

    public ChatSession() {
    }

    public ChatSession(String id, String title, String mode, long createdAt, long updatedAt) {
        this.id = id;
        this.title = title;
        this.mode = mode;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
