package com.example.learningassistant.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 应用级配置。
 *
 * <p>AI 部分兼容任何 OpenAI Chat Completions 风格的服务（OpenAI、DeepSeek、通义、
 * Ollama、vLLM 等）。没有配置 API Key 时自动进入本地演示模式。</p>
 *
 * <p>所有值都可以通过环境变量或 JVM 系统属性覆盖，例如
 * {@code AI_API_KEY}、{@code AI_BASE_URL}、{@code APP_TIME_ZONE}。</p>
 */
@Component
public class AppProperties {

    private final String timeZone;
    private final Ai ai;

    public AppProperties(
            @Value("${APP_TIME_ZONE:Asia/Shanghai}") String timeZone,
            @Value("${AI_BASE_URL:https://api.openai.com/v1}") String baseUrl,
            @Value("${AI_API_KEY:}") String apiKey,
            @Value("${AI_MODEL:gpt-4o-mini}") String model,
            @Value("${AI_TIMEOUT_SECONDS:60}") int timeoutSeconds,
            @Value("${AI_TEMPERATURE:0.7}") double temperature) {
        this.timeZone = isBlank(timeZone) ? "Asia/Shanghai" : timeZone.trim();
        this.ai = new Ai(baseUrl, apiKey, model, timeoutSeconds, temperature);
    }

    public String getTimeZone() {
        return timeZone;
    }

    public Ai getAi() {
        return ai;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** OpenAI 兼容接口配置。 */
    public static class Ai {

        private final String baseUrl;
        private final String apiKey;
        private final String model;
        private final int timeoutSeconds;
        private final double temperature;

        public Ai(String baseUrl, String apiKey, String model, int timeoutSeconds, double temperature) {
            this.baseUrl = isBlank(baseUrl) ? "https://api.openai.com/v1" : baseUrl.trim();
            this.apiKey = apiKey == null ? "" : apiKey.trim();
            this.model = isBlank(model) ? "gpt-4o-mini" : model.trim();
            this.timeoutSeconds = timeoutSeconds <= 0 ? 60 : timeoutSeconds;
            this.temperature = temperature < 0 || temperature > 2 ? 0.7 : temperature;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public String getModel() {
            return model;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public double getTemperature() {
            return temperature;
        }

        public boolean isConfigured() {
            return !isBlank(apiKey);
        }

        private static boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }
    }
}
