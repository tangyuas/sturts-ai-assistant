package com.example.leaningassistent.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.service.DashboardService;

import tools.jackson.databind.ObjectMapper;

@Component("dashboardAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DashboardAction extends BaseApiAction {

    private final DashboardService dashboard;

    public DashboardAction(ObjectMapper json, DashboardService dashboard) {
        super(json);
        this.dashboard = dashboard;
    }

    @Override
    public String execute() {
        return run(dashboard::dashboard);
    }
}
