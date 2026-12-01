package com.example.leaningassistent.config;

import org.apache.struts2.dispatcher.filter.StrutsPrepareAndExecuteFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import jakarta.servlet.DispatcherType;

/**
 * 把 Struts 2 的调度过滤器挂在 /api/* 上。
 *
 * <p>Spring Boot 只负责内嵌 Tomcat、配置与对象装配；所有业务请求均由 Struts Action 处理。
 * 前端静态资源仍由 Spring Boot 的静态资源处理器直接返回。</p>
 */
@Configuration
public class StrutsConfig {

    @Bean
    public FilterRegistrationBean<StrutsPrepareAndExecuteFilter> strutsFilter() {
        FilterRegistrationBean<StrutsPrepareAndExecuteFilter> registration =
                new FilterRegistrationBean<>(new StrutsPrepareAndExecuteFilter());
        registration.setName("struts2");
        registration.addUrlPatterns("/api/*");
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
        return registration;
    }
}
