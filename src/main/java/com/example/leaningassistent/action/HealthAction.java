package com.example.leaningassistent.action;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.ai.AiClient;
import com.example.leaningassistent.service.ApiView;
import com.example.leaningassistent.web.Payload;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

@Component("healthAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class HealthAction extends BaseApiAction {

    private final AiClient ai;
    private final TimeSupport time;
    private final String applicationName;

    public HealthAction(ObjectMapper json, AiClient ai, TimeSupport time,
                        @Value("${spring.application.name}") String applicationName) {
        super(json);
        this.ai = ai;
        this.time = time;
        this.applicationName = applicationName;
    }

    @Override
    public String execute() {
        return run(() -> Payload.map(
                "status", "ok",
                "service", applicationName,
                "time", time.iso(time.now()),
                "ai", ApiView.aiStatus(ai.isLive(), ai.model(), ai.providerName())
        ));
    }
}
