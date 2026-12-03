package com.example.learningassistant.action;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.service.ApiView;
import com.example.learningassistant.service.PlanService;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component("plansAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PlansAction extends BaseApiAction {

    private final PlanService planService;
    private final TimeSupport time;

    public PlansAction(ObjectMapper json, PlanService planService, TimeSupport time) {
        super(json);
        this.planService = planService;
        this.time = time;
    }

    @Override
    public String execute() {
        return run(() -> {
            int limit = Math.min(20, Math.max(1, intQuery("limit", 5)));
            List<Map<String, Object>> plans = planService.recent(limit).stream()
                    .map(plan -> ApiView.plan(plan, time))
                    .collect(Collectors.toList());
            return plans;
        });
    }
}
