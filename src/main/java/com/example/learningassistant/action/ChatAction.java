package com.example.learningassistant.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.service.ApiView;
import com.example.learningassistant.service.ChatService;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component("chatAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ChatAction extends BaseApiAction {

    private final ChatService chatService;
    private final TimeSupport time;

    public ChatAction(ObjectMapper json, ChatService chatService, TimeSupport time) {
        super(json);
        this.chatService = chatService;
        this.time = time;
    }

    @Override
    public String execute() {
        return run(() -> {
            ChatRequest body = body(ChatRequest.class);
            return ApiView.chatReply(
                    chatService.chat(body.getSessionId(), body.getMode(), body.getMessage()),
                    time
            );
        });
    }

    /** 对话请求体。 */
    public static class ChatRequest {

        private String sessionId;
        private String mode;
        private String message;

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
