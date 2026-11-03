package com.example.leaningassistent.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.domain.StudyPlan;
import com.example.leaningassistent.service.ApiView;
import com.example.leaningassistent.service.PlanService;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

@Component("planAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PlanGenerateAction extends BaseApiAction {

    private final PlanService planService;
    private final TimeSupport time;

    public PlanGenerateAction(ObjectMapper json, PlanService planService, TimeSupport time) {
        super(json);
        this.planService = planService;
        this.time = time;
    }

    @Override
    public String execute() {
        return run(() -> {
            PlanRequest body = body(PlanRequest.class);
            StudyPlan plan = planService.generate(
                    body.goal(),
                    body.level(),
                    body.weeklyHours() == null ? 6 : body.weeklyHours(),
                    body.weeks() == null ? 4 : body.weeks()
            );
            return ApiView.plan(plan, time);
        });
    }

    public record PlanRequest(String goal, String level, Integer weeklyHours, Integer weeks) {
    }
}
