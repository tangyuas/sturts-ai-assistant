package com.example.learningassistant.domain;

import java.util.List;

/** 一次对话的完整回复。 */
public class ChatReply {

    private String sessionId;
    private String sessionTitle;
    private String mode;
    private String reply;
    private List<String> followUps;
    private boolean degraded;
    private long createdAt;

    public ChatReply() {
    }

    public ChatReply(String sessionId, String sessionTitle, String mode, String reply,
                     List<String> followUps, boolean degraded, long createdAt) {
        this.sessionId = sessionId;
        this.sessionTitle = sessionTitle;
        this.mode = mode;
        this.reply = reply;
        this.followUps = followUps;
        this.degraded = degraded;
        this.createdAt = createdAt;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public List<String> getFollowUps() {
        return followUps;
    }

    public void setFollowUps(List<String> followUps) {
        this.followUps = followUps;
    }

    public boolean isDegraded() {
        return degraded;
    }

    public void setDegraded(boolean degraded) {
        this.degraded = degraded;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
