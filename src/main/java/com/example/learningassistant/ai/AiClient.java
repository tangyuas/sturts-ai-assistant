package com.example.learningassistant.ai;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.learningassistant.config.AppProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * 极简 OpenAI Chat Completions 兼容客户端（JDK 8 + Apache HttpClient 4.5）。
 *
 * <p>不绑定任何厂商 SDK，换 DeepSeek / 通义 / Ollama 时只需改 base-url、api-key、model。
 * 未配置 API Key 时 {@link #isLive()} 返回 false，服务层会自动使用本地演示内容。</p>
 */
@Component
public class AiClient {

    private static final Logger log = LoggerFactory.getLogger(AiClient.class);

    private final AppProperties.Ai config;
    private final ObjectMapper json;
    private final CloseableHttpClient http;

    public AiClient(AppProperties properties, ObjectMapper json) {
        this.config = properties.getAi();
        this.json = json;
        int timeoutMillis = Math.max(1, config.getTimeoutSeconds()) * 1000;
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Math.min(15000, timeoutMillis))
                .setConnectionRequestTimeout(timeoutMillis)
                .setSocketTimeout(timeoutMillis)
                .build();
        this.http = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build();
    }

    public boolean isLive() {
        return config.isConfigured();
    }

    public String getModel() {
        return isLive() ? config.getModel() : "本地演示引擎";
    }

    public String getProviderName() {
        if (!isLive()) {
            return "demo";
        }
        try {
            String host = URI.create(config.getBaseUrl()).getHost();
            return host == null || host.trim().isEmpty() ? "openai-compatible" : host;
        } catch (IllegalArgumentException ex) {
            return "openai-compatible";
        }
    }

    /**
     * 调用聊天补全。任何传输或协议错误都会被包装成 AiClientException，由上层决定降级。
     */
    public String complete(String systemPrompt, List<ChatTurn> history, double temperature, int maxTokens) {
        if (!isLive()) {
            throw new AiClientException("未配置 AI API Key");
        }

        ObjectNode body = json.createObjectNode();
        body.put("model", config.getModel());
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);

        ArrayNode messages = body.putArray("messages");
        ObjectNode system = messages.addObject();
        system.put("role", "system");
        system.put("content", systemPrompt);
        for (ChatTurn turn : history) {
            ObjectNode item = messages.addObject();
            item.put("role", turn.getRole());
            item.put("content", turn.getContent());
        }

        String endpoint = config.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";
        String requestJson;
        try {
            requestJson = json.writeValueAsString(body);
        } catch (JsonProcessingException ex) {
            throw new AiClientException("AI 请求序列化失败", ex);
        }

        HttpPost request = new HttpPost(endpoint);
        request.setHeader("Accept", "application/json");
        request.setEntity(new StringEntity(requestJson,
                ContentType.create("application/json", StandardCharsets.UTF_8)));
        if (!config.getApiKey().trim().isEmpty()) {
            request.setHeader("Authorization", "Bearer " + config.getApiKey());
        }

        try (CloseableHttpResponse response = http.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();
            HttpEntity entity = response.getEntity();
            String responseBody = entity == null ? "" : EntityUtils.toString(entity, StandardCharsets.UTF_8);
            if (statusCode < 200 || statusCode >= 300) {
                log.warn("AI 服务返回 HTTP {}: {}", statusCode, shorten(responseBody, 300));
                throw new AiClientException("AI 服务返回 HTTP " + statusCode);
            }

            JsonNode root;
            try {
                root = json.readTree(responseBody);
            } catch (JsonProcessingException ex) {
                throw new AiClientException("AI 响应解析失败", ex);
            }
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isTextual()) {
                return content.asText().trim();
            }
            if (content.isArray()) {
                StringBuilder text = new StringBuilder();
                for (JsonNode part : content) {
                    JsonNode value = part.path("text");
                    if (value.isTextual()) {
                        text.append(value.asText());
                    }
                }
                if (text.length() > 0) {
                    return text.toString().trim();
                }
            }
            throw new AiClientException("AI 返回内容为空");
        } catch (IOException ex) {
            throw new AiClientException("无法连接 AI 服务", ex);
        }
    }

    public String completeJson(String systemPrompt, String userPrompt) {
        return complete(systemPrompt,
                java.util.Collections.singletonList(new ChatTurn("user", userPrompt)), 0.4, 2400);
    }

    /**
     * 去掉模型偶尔包在 JSON 外面的 Markdown 代码围栏。
     */
    public static String stripCodeFence(String text) {
        if (text == null) {
            return "";
        }
        String value = text.trim();
        if (value.startsWith("```")) {
            int firstNewline = value.indexOf('\n');
            if (firstNewline >= 0) {
                value = value.substring(firstNewline + 1);
            }
            if (value.endsWith("```")) {
                value = value.substring(0, value.length() - 3);
            }
        }
        return value.trim();
    }

    private static String shorten(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max) + "…";
    }

    public static class AiClientException extends RuntimeException {
        public AiClientException(String message) {
            super(message);
        }

        public AiClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
