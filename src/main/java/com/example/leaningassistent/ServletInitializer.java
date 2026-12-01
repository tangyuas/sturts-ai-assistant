package com.example.leaningassistent;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * war 部署入口：当应用被放进外部 Tomcat / Jetty 等 Servlet 容器时，
 * 容器通过 SPI 找到本类，再由它启动同一个 Spring Boot 应用。
 *
 * <p>以 {@code java -jar app.war} 方式运行时不会走到这里，两条路径互不影响。</p>
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(LeaningAssistentApplication.class);
    }
}
