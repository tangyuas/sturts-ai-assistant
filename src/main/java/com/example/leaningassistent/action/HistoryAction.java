package com.example.leaningassistent.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.service.ChatService;

import tools.jackson.databind.ObjectMapper;

@Component("historyAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class HistoryAction extends BaseApiAction {

    private final ChatService chatService;

    public HistoryAction(ObjectMapper json, ChatService chatService) {
        super(json);
        this.chatService = chatService;
    }

    @Override
    public String execute() {
        return run(() -> chatService.history(query("sessionId", null)));
    }
}
