package com.example.learningassistant.domain;

/** 最近会话摘要。 */
public class SessionSummary {

    private String id;
    private String title;
    private String mode;
    private String preview;
    private long updatedAt;

    public SessionSummary() {
    }

    public SessionSummary(String id, String title, String mode, String preview, long updatedAt) {
        this.id = id;
        this.title = title;
        this.mode = mode;
        this.preview = preview;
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

    public String getPreview() {
        return preview;
    }

    public void setPreview(String preview) {
        this.preview = preview;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
