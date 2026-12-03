package com.example.learningassistant;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * 技术基线守卫：一旦有人把依赖或代码升级到 Jakarta EE 9+ / Tomcat 10+，测试立即失败。
 */
class BaselineComplianceTest {

    private static final Path PROJECT_ROOT = Paths.get("").toAbsolutePath();
    /** 动态拼接，避免仓库里出现被禁止的命名空间/框架字面量。 */
    private static final String FORBIDDEN_NAMESPACE = "jak" + "arta.";
    private static final String FORBIDDEN_BOOT = "spring" + "-boot";

    @Test
    void javaSourcesUseJavaxInsteadOfJakarta() throws IOException {
        List<Path> sources;
        try (Stream<Path> stream = Files.walk(PROJECT_ROOT.resolve("src/main/java"))) {
            sources = stream.filter(path -> path.toString().endsWith(".java")).collect(Collectors.toList());
        }

        assertThat(sources).hasSizeGreaterThan(20);
        for (Path source : sources) {
            String content = read(source);
            assertThat(content)
                    .as("禁止 Jakarta EE 9+ 命名空间: %s", source)
                    .doesNotContain("import " + FORBIDDEN_NAMESPACE)
                    .doesNotContain("package " + FORBIDDEN_NAMESPACE)
                    .doesNotContain("org.springframework.boot");
        }
    }

    @Test
    void pomUsesJavaEe8BaselineDependencies() throws IOException {
        String pom = read(PROJECT_ROOT.resolve("pom.xml")).toLowerCase();

        assertThat(pom)
                .contains("<maven.compiler.source>1.8</maven.compiler.source>")
                .contains("<maven.compiler.target>1.8</maven.compiler.target>")
                .contains("<packaging>war</packaging>")
                .contains("javax.servlet-api")
                .contains("mysql-connector-j")
                .contains("struts2-core")
                .contains("spring-framework-bom");

        assertThat(pom)
                .as("禁止 Jakarta EE 9+ 依赖坐标")
                .doesNotContain("<groupid>" + "jak" + "arta")
                .doesNotContain(FORBIDDEN_NAMESPACE + "servlet")
                .doesNotContain(FORBIDDEN_BOOT)
                .doesNotContain("tomcat-embed-core</artifactid>\n            <version>10")
                .doesNotContain("tomcat-embed-core</artifactid>\n            <version>11");
    }

    @Test
    void webXmlAndStrutsConfigStayOnServlet4AndStruts25() throws IOException {
        String webXml = read(PROJECT_ROOT.resolve("src/main/webapp/WEB-INF/web.xml"));
        assertThat(webXml)
                .contains("version=\"4.0\"")
                .contains("org.springframework.web.context.ContextLoaderListener")
                .contains("org.apache.struts2.dispatcher.filter.StrutsPrepareAndExecuteFilter")
                .doesNotContain(FORBIDDEN_NAMESPACE);

        String struts = read(PROJECT_ROOT.resolve("src/main/resources/struts.xml"));
        assertThat(struts)
                .contains("Struts Configuration 2.5")
                .doesNotContain(FORBIDDEN_NAMESPACE);
    }

    @Test
    void noLegacySpringBootOrJakartaArtifactsRemainInSources() throws IOException {
        List<String> forbidden = new ArrayList<String>();
        forbidden.add(FORBIDDEN_NAMESPACE);
        forbidden.add("org.springframework.boot");
        forbidden.add("tools.jackson");
        forbidden.add("java.net.http.HttpClient");
        forbidden.add(FORBIDDEN_BOOT + "-starter");

        List<Path> paths = new ArrayList<Path>();
        paths.add(PROJECT_ROOT.resolve("pom.xml"));
        paths.add(PROJECT_ROOT.resolve("src/main/webapp/WEB-INF/web.xml"));
        paths.add(PROJECT_ROOT.resolve("src/main/resources/struts.xml"));
        paths.add(PROJECT_ROOT.resolve("src/main/resources/applicationContext.xml"));

        for (Path path : paths) {
            String content = read(path);
            for (String token : forbidden) {
                assertThat(content)
                        .as("%s 不应出现旧基线标记 %s", path, token)
                        .doesNotContain(token);
            }
        }
    }

    private static String read(Path path) throws IOException {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }
}
