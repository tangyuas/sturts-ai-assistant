package com.example.leaningassistent.action;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.domain.StudyPlan;
import com.example.leaningassistent.service.ApiView;
import com.example.leaningassistent.service.PlanService;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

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
            List<Map<String, Object>> plans = planService.recent(Math.min(20, Math.max(1, intQuery("limit", 5))))
                    .stream()
                    .map(plan -> ApiView.plan(plan, time))
                    .toList();
            return plans;
        });
    }
}
