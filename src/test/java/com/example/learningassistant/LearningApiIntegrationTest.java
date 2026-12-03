package com.example.learningassistant;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 端到端验证：真实 Tomcat 9（javax.servlet 4.0）启动 webapp，
 * 请求依次经过 web.xml → Spring → Struts 2.5 → Service → H2（MySQL 模式）。
 */
class LearningApiIntegrationTest {

    private static final String H2_URL =
            "jdbc:h2:mem:learning_assistant_it;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    private static final ObjectMapper JSON = new ObjectMapper();

    private static Tomcat tomcat;
    private static int port;

    @BeforeAll
    static void startServer() throws Exception {
        System.setProperty("db.url", H2_URL);
        System.setProperty("db.driver", "org.h2.Driver");
        System.setProperty("db.username", "sa");
        System.setProperty("db.password", "");
        System.setProperty("db.schema", "classpath:db/h2/schema.sql");
        System.setProperty("db.init", "true");
        System.setProperty("AI_API_KEY", "");
        System.setProperty("APP_TIME_ZONE", "Asia/Shanghai");

        Class.forName("org.h2.Driver");
        try (Connection connection = DriverManager.getConnection(H2_URL, "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("DROP ALL OBJECTS");
        }

        Path baseDir = Files.createTempDirectory("learning-assistant-tomcat");
        tomcat = new Tomcat();
        tomcat.setBaseDir(baseDir.toString());
        tomcat.setPort(0);
        tomcat.getConnector();

        String webapp = new File("src/main/webapp").getAbsolutePath();
        Context context = tomcat.addWebapp("", webapp);
        context.setParentClassLoader(LearningApiIntegrationTest.class.getClassLoader());

        tomcat.start();
        port = tomcat.getConnector().getLocalPort();
    }

    @AfterAll
    static void stopServer() throws Exception {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
    }

    @Test
    void fullLearningLoopWorksThroughStruts() throws Exception {
        JsonNode health = request("GET", "/api/health", null);
        assertThat(health.path("ok").asBoolean()).isTrue();
        assertThat(health.path("data").path("status").asText()).isEqualTo("ok");
        assertThat(health.path("data").path("ai").path("mode").asText()).isEqualTo("demo");

        JsonNode chat = request("POST", "/api/chat", body(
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

        JsonNode plan = request("POST", "/api/plan", body(
                "goal", "掌握 Java 并发编程",
                "level", "intermediate",
                "weeklyHours", 6,
                "weeks", 4
        ));
        assertThat(plan.path("data").path("milestones")).hasSize(4);
        assertThat(plan.path("data").path("source").asText()).isEqualTo("demo");

        JsonNode quiz = request("POST", "/api/quiz", body(
                "topic", "Java",
                "difficulty", "medium",
                "count", 3
        ));
        String quizId = quiz.path("data").path("id").asText();
        assertThat(quiz.path("data").path("questions")).hasSize(3);
        assertThat(quiz.path("data").path("questions").get(0).has("answerIndex")).isFalse();

        JsonNode result = request("POST", "/api/quiz/grade", body(
                "quizId", quizId,
                "answers", Arrays.asList(0, 1, 2)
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
        Response response = send("POST", "/api/chat", body("message", " "));
        assertThat(response.status).isEqualTo(400);
        JsonNode body = JSON.readTree(response.body);
        assertThat(body.path("ok").asBoolean()).isFalse();
        assertThat(body.path("code").asText()).isEqualTo("BAD_REQUEST");
    }

    @Test
    void staticHomePageIsServedByTomcat() throws Exception {
        Response response = send("GET", "/", null);
        assertThat(response.status).isEqualTo(200);
        assertThat(response.contentType).contains("text/html");
        assertThat(response.body).contains("知序");
    }

    private JsonNode request(String method, String path, Map<String, Object> body) throws Exception {
        Response response = send(method, path, body);
        assertThat(response.status)
                .as("HTTP status for %s %s: %s", method, path, response.body)
                .isBetween(200, 299);
        return JSON.readTree(response.body);
    }

    private Response send(String method, String path, Map<String, Object> body) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)
                new URL("http://127.0.0.1:" + port + path).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(20000);
        connection.setRequestProperty("Accept", "application/json");
        if (body != null) {
            byte[] bytes = JSON.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(bytes);
            }
        }

        int status = connection.getResponseCode();
        InputStream input = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String text = input == null ? "" : readAll(input);
        String contentType = connection.getContentType();
        connection.disconnect();
        return new Response(status, text, contentType);
    }

    private static String readAll(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    private static Map<String, Object> body(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return map;
    }

    private static final class Response {
        private final int status;
        private final String body;
        private final String contentType;

        private Response(int status, String body, String contentType) {
            this.status = status;
            this.body = body;
            this.contentType = contentType;
        }
    }
}
