package com.example.leaningassistent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 应用级配置。AI 部分兼容任何 OpenAI Chat Completions 风格的服务。
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(String timeZone, Ai ai) {

    public AppProperties {
        if (timeZone == null || timeZone.isBlank()) {
            timeZone = "Asia/Shanghai";
        }
        if (ai == null) {
            ai = new Ai(null, null, null, 60, 0.7);
        }
    }

    public record Ai(String baseUrl, String apiKey, String model, int timeoutSeconds, double temperature) {

        public Ai {
            if (baseUrl == null || baseUrl.isBlank()) {
                baseUrl = "https://api.openai.com/v1";
            }
            if (model == null || model.isBlank()) {
                model = "gpt-4o-mini";
            }
            if (timeoutSeconds <= 0) {
                timeoutSeconds = 60;
            }
            if (temperature < 0 || temperature > 2) {
                temperature = 0.7;
            }
            apiKey = apiKey == null ? "" : apiKey.trim();
        }

        public boolean configured() {
            return !apiKey.isBlank();
        }
    }
}
