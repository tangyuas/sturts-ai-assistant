package com.example.leaningassistent.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.service.DashboardService;

import tools.jackson.databind.ObjectMapper;

@Component("bootstrapAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class BootstrapAction extends BaseApiAction {

    private final DashboardService dashboard;

    public BootstrapAction(ObjectMapper json, DashboardService dashboard) {
        super(json);
        this.dashboard = dashboard;
    }

    @Override
    public String execute() {
        return run(dashboard::bootstrap);
    }
}
