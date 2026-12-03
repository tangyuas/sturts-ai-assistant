package com.example.learningassistant.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.domain.StudyPlan;
import com.example.learningassistant.service.ApiView;
import com.example.learningassistant.service.PlanService;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.databind.ObjectMapper;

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
            int weeklyHours = body.getWeeklyHours() == null ? 6 : body.getWeeklyHours();
            int weeks = body.getWeeks() == null ? 4 : body.getWeeks();
            StudyPlan plan = planService.generate(body.getGoal(), body.getLevel(), weeklyHours, weeks);
            return ApiView.plan(plan, time);
        });
    }

    /** 学习计划生成请求体。 */
    public static class PlanRequest {

        private String goal;
        private String level;
        private Integer weeklyHours;
        private Integer weeks;

        public String getGoal() {
            return goal;
        }

        public void setGoal(String goal) {
            this.goal = goal;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public Integer getWeeklyHours() {
            return weeklyHours;
        }

        public void setWeeklyHours(Integer weeklyHours) {
            this.weeklyHours = weeklyHours;
        }

        public Integer getWeeks() {
            return weeks;
        }

        public void setWeeks(Integer weeks) {
            this.weeks = weeks;
        }
    }
}
