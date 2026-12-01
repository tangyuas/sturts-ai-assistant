package com.example.leaningassistent.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.config.AppProperties;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * 极简 OpenAI Chat Completions 兼容客户端。
 *
 * <p>不绑定任何厂商 SDK，换 DeepSeek / 通义 / Ollama 时只需改 base-url、api-key、model。
 * 未配置 API Key 时 {@link #isLive()} 返回 false，服务层会自动使用本地演示内容。</p>
 */
@Component
public class AiClient {

    private static final Logger log = LoggerFactory.getLogger(AiClient.class);

    private final AppProperties.Ai config;
    private final ObjectMapper json;
    private final HttpClient http;

    public AiClient(AppProperties properties, ObjectMapper json) {
        this.config = properties.ai();
        this.json = json;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(Math.min(15, config.timeoutSeconds())))
                .build();
    }

    public boolean isLive() {
        return config.configured();
    }

    public String model() {
        return isLive() ? config.model() : "本地演示引擎";
    }

    public String providerName() {
        if (!isLive()) {
            return "demo";
        }
        try {
            String host = URI.create(config.baseUrl()).getHost();
            return host == null || host.isBlank() ? "openai-compatible" : host;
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
        body.put("model", config.model());
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);

        ArrayNode messages = body.putArray("messages");
        ObjectNode system = messages.addObject();
        system.put("role", "system");
        system.put("content", systemPrompt);
        for (ChatTurn turn : history) {
            ObjectNode item = messages.addObject();
            item.put("role", turn.role());
            item.put("content", turn.content());
        }

        String endpoint = config.baseUrl().replaceAll("/+$", "") + "/chat/completions";
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(config.timeoutSeconds()))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body), StandardCharsets.UTF_8));
        if (!config.apiKey().isBlank()) {
            request.header("Authorization", "Bearer " + config.apiKey());
        }

        try {
            HttpResponse<String> response = http.send(request.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("AI 服务返回 HTTP {}: {}", response.statusCode(), shorten(response.body(), 300));
                throw new AiClientException("AI 服务返回 HTTP " + response.statusCode());
            }

            JsonNode root = json.readTree(response.body());
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isTextual()) {
                return content.asString().trim();
            }
            if (content.isArray()) {
                StringBuilder text = new StringBuilder();
                content.values().forEach(part -> {
                    JsonNode value = part.path("text");
                    if (value.isTextual()) {
                        text.append(value.asString());
                    }
                });
                if (!text.isEmpty()) {
                    return text.toString().trim();
                }
            }
            throw new AiClientException("AI 返回内容为空");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AiClientException("AI 请求被中断", ex);
        } catch (IOException ex) {
            throw new AiClientException("无法连接 AI 服务", ex);
        } catch (RuntimeException ex) {
            if (ex instanceof AiClientException ai) {
                throw ai;
            }
            throw new AiClientException("AI 响应解析失败", ex);
        }
    }

    public String completeJson(String systemPrompt, String userPrompt) {
        return complete(systemPrompt, List.of(new ChatTurn("user", userPrompt)), 0.4, 2400);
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
