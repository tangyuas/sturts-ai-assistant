package com.example.learningassistant.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 容器级基础 Bean。 */
@Configuration
public class AppConfig {

    /**
     * 统一 JSON 序列化器。领域对象按 JavaBean 约定输出，未知字段忽略，
     * 便于 AI 返回的 JSON 在字段增减时保持兼容。
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }
}
