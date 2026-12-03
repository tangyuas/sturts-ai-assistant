package com.example.learningassistant.action;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.ai.AiClient;
import com.example.learningassistant.service.ApiView;
import com.example.learningassistant.web.Payload;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component("healthAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class HealthAction extends BaseApiAction {

    private final AiClient ai;
    private final TimeSupport time;
    private final String applicationName;

    public HealthAction(ObjectMapper json, AiClient ai, TimeSupport time,
                        @Value("${app.name}") String applicationName) {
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
                "ai", ApiView.aiStatus(ai.isLive(), ai.getModel(), ai.getProviderName())
        ));
    }
}
