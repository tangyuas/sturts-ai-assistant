# 课程技术基线 · 知序 AI 学习工作室

本项目从原 Spring Boot 4 / Jakarta EE 11 / Tomcat 11 / JDK 17 方案，
**整体迁移到全课程统一的 Java EE 8 基线**。本文件记录版本矩阵、红线、落地方式和验证结果。

## 1. 固定版本矩阵

| 组件 | 版本 | 坐标 / 说明 |
|---|---|---|
| Java EE API | Servlet 4.0.1 | `javax.servlet:javax.servlet-api:4.0.1`（provided） |
| JSP API | 2.3.3 | `javax.servlet.jsp:javax.servlet.jsp-api:2.3.3`（provided） |
| Servlet 容器 | **Tomcat 9.0.x** | 外部部署，WAR 不打包容器 |
| JDK | **8 / 11** | `maven.compiler.source/target=1.8`，JDK 9+ 编译时 `release=8` |
| Maven | 3.8+ | 仓库自带 Maven Wrapper 3.10.0 |
| 数据库 | **MySQL 8.0.x** | InnoDB、`utf8mb4`、`utf8mb4_0900_ai_ci` |
| JDBC 驱动 | 8.0.33 | `com.mysql:mysql-connector-j:8.0.33` |
| Web 框架 | Struts 2.5.33 | `struts2-core`、`struts2-spring-plugin` |
| Spring | 5.3.39 | BOM 统一锁定；`spring-context/web/jdbc/tx` |
| JSON | Jackson 2.15.4 | `com.fasterxml.jackson.core:jackson-databind` |
| 连接池 | HikariCP 4.0.3 | JDK 8 兼容 |
| HTTP 客户端 | HttpClient 4.5.14 | 替代 `java.net.http.HttpClient` |
| 日志 | SLF4J 1.7.36 + Log4j2 2.20.0 | `log4j-slf4j-impl` 桥接 |
| 测试 | JUnit 5.10.2 / AssertJ 3.24.2 | Java 8 兼容 |
| 测试容器 | 嵌入式 Tomcat 9.0.98 | test scope |
| 测试数据库 | H2 2.2.224 | test scope，`MODE=MySQL` |

## 2. 三条红线

1. **不引入 Jakarta EE 9+**：不使用 `Servlet 5+`、`JSP 3+`、`Jakarta REST` 等命名空间。
2. **不使用 Tomcat 10+**：WAR 只能部署在 Tomcat 9.x；Tomcat 10/11 的 API 命名空间不兼容。
3. **源码/配置/WAR 依赖不出现 Jakarta 命名空间**：由 `BaselineComplianceTest` 和构建产物扫描双重检查。

## 3. 落地方式

### 3.1 Web 层

- `src/main/webapp/WEB-INF/web.xml` 声明 **Servlet 4.0**、`metadata-complete="true"`。
- `CharacterEncodingFilter` → `StrutsPrepareAndExecuteFilter`（仅映射 `/api/*`）。
- Struts 2.5 的 Action 通过 `struts2-spring-plugin` 从 Spring 根上下文获取（prototype）。
- 前端静态资源放在 `src/main/webapp`，由 Tomcat DefaultServlet 提供。

### 3.2 容器与 DI

- 删除 Spring Boot 启动类和 `ServletInitializer`。
- `web.xml` 使用 `ContextLoaderListener` 加载 `classpath:applicationContext.xml`。
- `applicationContext.xml` 声明 HikariCP、`JdbcTemplate`、`DataSourceTransactionManager`、
  `<tx:annotation-driven/>`、组件扫描和 `PropertySourcesPlaceholderConfigurer`。
- `AppConfig` 提供 Jackson 2 `ObjectMapper`。

### 3.3 Java 语言级别

原实现使用了 record、text block、switch 表达式、`List.of`、`Stream.toList()`、
`String.isBlank()`、`java.net.http.HttpClient` 等 Java 11+/15+/16+ 特性，迁移时：

| 旧写法 | 新写法 |
|---|---|
| `record` | 无参构造 + getter/setter 的 JavaBean |
| text block | 字符串拼接 / `String.format` |
| switch 表达式 | 传统 `switch` 语句 |
| `List.of` / `Set.of` | `Arrays.asList` / `Collections.unmodifiableSet` |
| `Stream.toList()` | `collect(Collectors.toList())` |
| `String.isBlank()` | `trim().isEmpty()` |
| `readAllBytes()` | Spring `StreamUtils.copyToByteArray` |
| `java.net.http.HttpClient` | Apache HttpClient 4.5 |
| `tools.jackson.*` | `com.fasterxml.jackson.*` |
| Jakarta EE 9+ 命名空间（Servlet 5+） | `javax.servlet.*` |

### 3.4 数据库

- 生产：MySQL 8，`db/mysql/init.sql` 建库建账号，`db/mysql/schema.sql` 建表。
- 测试：H2 2.2.224 `MODE=MySQL`，脚本 `db/h2/schema.sql`。
- 时间字段统一 `BIGINT`（epoch millis），避免时区差异。
- `DatabaseInitializer` 启动时执行 `db.schema`，由 `db.init` 开关控制。

### 3.5 构建

- `pom.xml` 的 `<packaging>war</packaging>`，`finalName=learning-assistant`。
- 根目录 `db/` 通过 `<resources>` 打进 `WEB-INF/classes/db/`。
- JDK 9+ 上激活 `jdk9-plus` profile，使用 `release=8` 编译，确保不误用 Java 9+ API。
- 无 Spring Boot parent、无 Boot Maven 插件、无内嵌 Tomcat 运行时依赖。

## 4. 合规验证

```powershell
# 1) 单元 + 嵌入式 Tomcat 9 集成测试 + 基线守卫
.\mvnw.cmd test

# 2) 全仓扫描 Jakarta 命名空间
Get-ChildItem -Recurse -File src,pom.xml,db | Select-String -Pattern ('jak' + 'arta\.')

# 3) WAR 依赖扫描
& "$env:JAVA_HOME\bin\jar.exe" tf target\learning-assistant.war |
  Select-String -Pattern 'tomcat-embed|spring[-]boot|jakarta'

# 4) 字节码版本
& "$env:JAVA_HOME\bin\javap.exe" -verbose `
  -classpath target\classes com.example.learningassistant.action.BaseApiAction |
  Select-String 'major version'
```

预期：

- 第 2、3 步无输出；
- 第 4 步输出 `major version: 52`；
- `mvn test` 全部通过（9 个测试），其中 `BaselineComplianceTest` 4 个。

## 5. 迁移记录

| 旧方案 | 新方案 |
|---|---|
| Spring Boot 4.1.2（Jakarta EE 11） | 普通 Spring 5.3.39 WAR + `web.xml` |
| 内嵌 Tomcat 11 | 外部 Tomcat 9.0.x |
| Struts 7.4.0（`org.apache.struts2.action.*`） | Struts 2.5.33（`org.apache.struts2.interceptor.*`） |
| Jakarta EE 9+ 命名空间（Servlet 5+） | `javax.servlet.*` |
| Jackson 3（`tools.jackson.*`） | Jackson 2（`com.fasterxml.jackson.*`） |
| Java 17 record / text block | Java 8 JavaBean / 字符串拼接 |
| H2 文件库（生产） | MySQL 8（生产）+ H2（仅测试） |
| `java.net.http.HttpClient` | Apache HttpClient 4.5.14 |
| 可执行 WAR（`java -jar`） | 标准 WAR，部署到 Tomcat 9 |

## 6. 注意事项

- 不要用 JDK 17+ 运行 Tomcat 9 上的本项目；课程验收环境固定 JDK 8/11。
- 不要在 `pom.xml` 中引入 Spring Boot parent、Jakarta API 或 Tomcat 10+ 依赖。
- 升级 Struts/Spring 时只能在 2.5.x / 5.3.x 线内做安全补丁，不能跨到 6+/7+ 或 6.x。
- MySQL 8 的 `utf8mb4_0900_ai_ci` 与 MySQL 5.7 不兼容；本课程固定 MySQL 8。
