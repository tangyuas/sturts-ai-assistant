package com.example.learningassistant.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.service.DashboardService;
import com.fasterxml.jackson.databind.ObjectMapper;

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
