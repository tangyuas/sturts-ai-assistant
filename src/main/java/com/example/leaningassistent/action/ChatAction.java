package com.example.leaningassistent.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.service.ApiView;
import com.example.leaningassistent.service.ChatService;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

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
                    chatService.chat(body.sessionId(), body.mode(), body.message()),
                    time
            );
        });
    }

    public record ChatRequest(String sessionId, String mode, String message) {
    }
}
