package com.example.learningassistant.ai;

/** 一轮对话消息（system / user / assistant）。 */
public class ChatTurn {

    private final String role;
    private final String content;

    public ChatTurn(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }
}
