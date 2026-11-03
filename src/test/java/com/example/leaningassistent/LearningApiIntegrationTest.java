package com.example.leaningassistent;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * 端到端验证：请求确实经过 Struts 过滤器、Action、Service、H2，再返回 JSON。
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.ai.api-key="
)
@ActiveProfiles("test")
class LearningApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private ObjectMapper json;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Test
    void fullLearningLoopWorksThroughStruts() throws Exception {
        JsonNode health = request("GET", "/api/health", null);
        assertThat(health.path("ok").asBoolean()).isTrue();
        assertThat(health.path("data").path("status").asText()).isEqualTo("ok");
        assertThat(health.path("data").path("ai").path("mode").asText()).isEqualTo("demo");

        JsonNode chat = request("POST", "/api/chat", Map.of(
                "mode", "tutor",
                "message", "我想理解 Java 的 HashMap 扩容机制"
        ));
        assertThat(chat.path("ok").asBoolean()).isTrue();
        String sessionId = chat.path("data").path("sessionId").asText();
        assertThat(sessionId).isNotBlank();
        assertThat(chat.path("data").path("reply").asText()).isNotBlank();
        assertThat(chat.path("data").path("degraded").asBoolean()).isFalse();

        JsonNode history = request("GET", "/api/history?sessionId=" + sessionId, null);
        assertThat(history.path("data").path("messages")).hasSize(2);

        JsonNode plan = request("POST", "/api/plan", Map.of(
                "goal", "掌握 Java 并发编程",
                "level", "intermediate",
                "weeklyHours", 6,
                "weeks", 4
        ));
        assertThat(plan.path("data").path("milestones")).hasSize(4);
        assertThat(plan.path("data").path("source").asText()).isEqualTo("demo");

        JsonNode quiz = request("POST", "/api/quiz", Map.of(
                "topic", "Java",
                "difficulty", "medium",
                "count", 3
        ));
        String quizId = quiz.path("data").path("id").asText();
        assertThat(quiz.path("data").path("questions")).hasSize(3);
        assertThat(quiz.path("data").path("questions").get(0).has("answerIndex")).isFalse();

        JsonNode result = request("POST", "/api/quiz/grade", Map.of(
                "quizId", quizId,
                "answers", List.of(0, 1, 2)
        ));
        assertThat(result.path("data").path("total").asInt()).isEqualTo(3);
        assertThat(result.path("data").path("reviews")).hasSize(3);

        JsonNode bootstrap = request("GET", "/api/bootstrap", null);
        JsonNode stats = bootstrap.path("data").path("stats");
        assertThat(stats.path("sessions").asInt()).isEqualTo(1);
        assertThat(stats.path("quizTotal").asInt()).isEqualTo(3);
        assertThat(stats.path("planCount").asInt()).isEqualTo(1);
        assertThat(stats.path("topicsTracked").asInt()).isEqualTo(1);
        assertThat(bootstrap.path("data").path("sessions")).hasSize(1);
        assertThat(bootstrap.path("data").path("plans")).hasSize(1);
    }

    @Test
    void validationErrorsReturnJsonAndHttp400() throws Exception {
        HttpResponse<String> response = send("POST", "/api/chat", Map.of("message", " "));
        assertThat(response.statusCode()).isEqualTo(400);
        JsonNode body = json.readTree(response.body());
        assertThat(body.path("ok").asBoolean()).isFalse();
        assertThat(body.path("code").asText()).isEqualTo("BAD_REQUEST");
    }

    private JsonNode request(String method, String path, Object body) throws Exception {
        HttpResponse<String> response = send(method, path, body);
        assertThat(response.statusCode())
                .as("HTTP status for %s %s: %s", method, path, response.body())
                .isBetween(200, 299);
        return json.readTree(response.body());
    }

    private HttpResponse<String> send(String method, String path, Object body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json");
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json; charset=utf-8")
                    .method(method, HttpRequest.BodyPublishers.ofString(
                            json.writeValueAsString(body), StandardCharsets.UTF_8));
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
