# 知序 · AI 学习工作室

> 一个用 **Java EE 8（javax.servlet）+ Struts 2.5 + Spring 5.3 + MySQL 8** 构建的 Web AI 学习助手，
> 以 **Tomcat 9 + JDK 8/11 + Maven** 为固定运行基线，可直接打成 WAR 部署。

![知序首页](docs/preview.png)

## 技术基线（全课程统一）

| 层次 | 固定选型 | 版本 / 约束 |
|---|---|---|
| Java EE API | Servlet 4.0、JSP 2.3 | `javax.servlet.*`、`javax.servlet.jsp.*` |
| Servlet 容器 | **Apache Tomcat 9.x** | 只使用 javax 命名空间，**不使用 Tomcat 10/11** |
| JDK | **JDK 8 或 JDK 11** | `source/target = 1.8`，字节码 major version 52 |
| 构建 | **Maven**（仓库自带 `mvnw`） | `<packaging>war</packaging>` |
| 数据库 | **MySQL 8.x** | InnoDB、`utf8mb4`、`utf8mb4_0900_ai_ci`、Connector/J 8.0.33 |
| Web 框架 | Apache Struts 2.5.33 | `StrutsPrepareAndExecuteFilter`，javax 兼容 |
| 容器/DI | Spring Framework 5.3.39 | 通过 `web.xml` 的 `ContextLoaderListener` 启动 |
| JSON | Jackson 2.15.4 | `com.fasterxml.jackson.*` |
| 连接池 | HikariCP 4.0.3 | JDK 8 兼容线 |
| AI HTTP 客户端 | Apache HttpClient 4.5.14 | 不使用 Java 11+ 的 `java.net.http` |
| 日志 | SLF4J 1.7.36 + Log4j2 2.20.0 | 控制台 + Tomcat `logs/` |
| 测试 | JUnit 5.10.2 + H2 2.2.224 + 嵌入式 Tomcat 9.0.98 | H2 仅测试作用域，生产只用 MySQL |

> **三条红线**：不引入 Jakarta EE 9+；不使用 Tomcat 10+；仓库源码、配置和 WAR 依赖中不出现
> Jakarta EE 9+ 命名空间。`BaselineComplianceTest` 会持续守护这三条约束。

## 这是什么

知序不是一个「套一个聊天框」的 Demo，而是可继续生长的学习产品骨架：

- **启发式对话**：先用问题定位卡点，再给最小提示，不直接灌答案。
- **费曼式概念拆解**：一句话版本 → 生活类比 → 三步拆解 → 常见误区 → 自测问题。
- **周学习路线**：把目标拆成 1–12 周、可执行、可验收的阶段任务。
- **诊断测验**：3–6 道选择题，即时判分、逐题解析、更新知识掌握度。
- **学习脉搏**：连续学习、周投入、测验正确率、主题掌握度、最近活动。
- **零密钥可体验**：没有配置模型时自动使用本地演示内容，整条产品链路仍然可用。
- **任意 OpenAI 兼容模型**：OpenAI、DeepSeek、通义、Ollama、vLLM 等只需改环境变量。

## 架构

```text
浏览器
  │  GET /learning-assistant/            ──► Tomcat 9 DefaultServlet ──► index.html / app.js / styles.css
  │  /learning-assistant/api/*  (JSON)
  ▼
CharacterEncodingFilter (UTF-8)
  ▼
StrutsPrepareAndExecuteFilter            Apache Struts 2.5.33（javax.servlet）
  ▼
ChatAction / PlanGenerateAction / QuizGradeAction ...
  ▼
ChatService / PlanService / QuizService / DashboardService
  ▼
JdbcTemplate + HikariCP ──► MySQL 8
AiClient ──► OpenAI-Compatible API（未配置 Key 时走本地演示内容）
```

- Spring 根上下文负责 Service / Repository / DataSource / ObjectMapper 的装配。
- Struts Action 使用 **prototype** 作用域，由 `struts2-spring-plugin` 从 Spring 容器按 bean id 获取。
- 业务 JSON 由 `BaseApiAction` 直接写回响应，HTTP 状态码、UTF-8、错误信封完全可控。

## 快速开始

### 0. 环境检查

```powershell
java -version        # 1.8.x 或 11.x
mvn -v               # 或使用仓库自带 .\mvnw.cmd
```

> 本机若同时装有多个 JDK，请先设置 `JAVA_HOME` 指向 JDK 8/11。
> **不要用 JDK 17+ 运行 Tomcat 9 上的本项目**；编译期虽然可以用高版本 JDK 的 `release=8`，但课程基线要求运行在 8/11。

### 1. 初始化 MySQL 8

用具有建库权限的账号执行一次：

```powershell
cmd /c "mysql -u root -p < db\mysql\init.sql"
```

脚本会创建：

- 数据库 `learning_assistant`（`utf8mb4` / `utf8mb4_0900_ai_ci`）
- 应用账号 `learning / learning123`
- 对 `learning_assistant.*` 的授权

应用启动时会自动执行 `db/mysql/schema.sql` 建表（`db.init=true`）。
也可以手工执行：

```powershell
cmd /c "mysql -u learning -p learning_assistant < db\mysql\schema.sql"
```

### 2. 构建 WAR

```powershell
.\mvnw.cmd clean package
```

Linux / macOS：

```bash
./mvnw clean package
```

产物：`target/learning-assistant.war`。

### 3. 部署到 Tomcat 9

```powershell
# 1) 停止旧应用（如果正在运行）
& "$env:CATALINA_HOME\bin\shutdown.bat"

# 2) 复制 WAR
Copy-Item target\learning-assistant.war "$env:CATALINA_HOME\webapps\" -Force

# 3) 启动 Tomcat 9
& "$env:CATALINA_HOME\bin\startup.bat"
```

访问：

```text
http://localhost:8080/learning-assistant/
```

WAR 文件名决定上下文路径；本项目的 `finalName` 是 `learning-assistant`。
前端资源全部使用相对路径，因此部署为 `/learning-assistant` 或 ROOT 都能正常工作。

### 4. 配置数据库连接

`src/main/resources/app.properties` 中的默认值：

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://127.0.0.1:3306/learning_assistant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
db.username=learning
db.password=learning123
```

优先级：**JVM 系统属性 > 环境变量 > `app.properties`**。常用环境变量：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `DB_URL` | `jdbc:mysql://127.0.0.1:3306/learning_assistant?...` | JDBC URL |
| `DB_USERNAME` | `learning` | 数据库账号 |
| `DB_PASSWORD` | `learning123` | 数据库密码 |
| `DB_DRIVER` | `com.mysql.cj.jdbc.Driver` | 驱动类 |
| `DB_INIT` | `true` | 启动时是否执行建表脚本 |
| `DB_SCHEMA` | `classpath:db/mysql/schema.sql` | 建表脚本位置 |
| `APP_TIME_ZONE` | `Asia/Shanghai` | 学习统计时区 |

Tomcat 进程的环境变量请在 `$CATALINA_HOME/bin/setenv.bat`（Windows）或 `setenv.sh`（Linux）里设置，
不要在浏览器里传数据库密码。

### 5. 接入真实模型（可选）

```powershell
$env:AI_BASE_URL="https://api.deepseek.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="deepseek-chat"
```

| 变量 | 默认值 | 说明 |
|---|---|---|
| `AI_BASE_URL` | `https://api.openai.com/v1` | 不包含 `/chat/completions` |
| `AI_API_KEY` | 空 | 为空即本地演示模式 |
| `AI_MODEL` | `gpt-4o-mini` | 模型名 |
| `AI_TIMEOUT_SECONDS` | `60` | HTTP 超时 |
| `AI_TEMPERATURE` | `0.7` | 对话温度；计划/测验固定 0.4 |

模型超时、返回异常或 JSON 结构不合法时，计划/测验会自动降级到本地内容，聊天会返回降级提示。

### 6. 运行测试

```powershell
.\mvnw.cmd test
```

测试使用 **H2 2.2.224（MODE=MySQL）** 和 **嵌入式 Tomcat 9.0.98**，不需要本机 MySQL：

- `BaselineComplianceTest`：扫描源码/POM/WEB-INF，守住 Java EE 8 基线。
- `DemoContentTest`：本地演示内容的结构与题库校验。
- `LearningApiIntegrationTest`：真实 Tomcat 9 + web.xml + Spring + Struts + H2 的端到端闭环。

## API

统一响应信封：

```json
{ "ok": true, "data": {} }
```

错误：

```json
{ "ok": false, "code": "BAD_REQUEST", "error": "先写下你想学的问题吧。" }
```

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/health` | 服务与 AI 模式 |
| GET | `/api/bootstrap` | 首页统计、会话、路线、AI 状态 |
| POST | `/api/chat` | `{sessionId?, mode, message}` |
| GET | `/api/history?sessionId=` | 会话历史 |
| POST | `/api/plan` | `{goal, level, weeklyHours, weeks}` |
| GET | `/api/plans?limit=` | 最近路线 |
| POST | `/api/quiz` | `{topic, difficulty, count}` |
| POST | `/api/quiz/grade` | `{quizId, answers:[0,1,2...]}` |
| GET | `/api/dashboard` | 学习统计 |

`mode`：`tutor` / `explain` / `plan` / `quiz`。
`level`：`beginner` / `basic` / `intermediate` / `advanced`。
`difficulty`：`easy` / `medium` / `hard`。

完整字段与示例见 [API.md](API.md)。

## 目录

```text
pom.xml                         Maven WAR 工程（无 Spring Boot parent）
db/
├── mysql/init.sql              建库、建账号（root 执行一次）
├── mysql/schema.sql            MySQL 8 建表（应用启动自动执行）
└── h2/schema.sql               测试用 H2 建表

src/main/java/com/example/learningassistant
├── action/                     Struts 2.5 Action：参数、JSON、状态码
├── ai/                         AiClient、PromptLibrary、本地演示内容
├── config/                     AppProperties、ObjectMapper、DatabaseInitializer
├── domain/                     会话、消息、计划、测验等 JavaBean
├── repository/                 JdbcTemplate 数据访问
├── service/                    对话 / 计划 / 测验 / 统计 / API 视图
└── web/                        Payload、ApiException、时区工具

src/main/webapp
├── WEB-INF/web.xml             Servlet 4.0 部署描述符
├── index.html                  单页前端
├── app.js
├── styles.css
└── favicon.svg

src/main/resources
├── applicationContext.xml      Spring 根上下文 + HikariCP + 事务
├── struts.xml                  Action ↔ URL 映射
├── app.properties              数据库默认配置
└── log4j2.xml                  日志
```

## 数据表

| 表 | 用途 |
|---|---|
| `chat_session` / `chat_message` | 会话与消息 |
| `study_plan` | 学习路线（JSON 快照） |
| `quiz_set` | 生成后的题集（含答案，24 小时后清理） |
| `quiz_attempt` | 测验成绩 |
| `topic_progress` | 主题掌握度（滑动平均） |
| `learning_event` | 学习事件，用于连续天数与周统计 |

时间字段统一存 `BIGINT`（epoch milliseconds），避免 JDBC 时区差异。

## 合规自检

```powershell
# 1) 测试中自带基线守卫
.\mvnw.cmd test

# 2) 全仓扫描 Jakarta 命名空间（应无结果）
Get-ChildItem -Recurse -File src,pom.xml,db | Select-String -Pattern ('jak' + 'arta\.')

# 3) WAR 中不应出现 Tomcat 10/11、Spring Boot、Jakarta 依赖
& "$env:JAVA_HOME\bin\jar.exe" tf target\learning-assistant.war | Select-String -Pattern 'tomcat-embed|spring[-]boot|jakarta'

# 4) 字节码应为 Java 8（major version 52）
& "$env:JAVA_HOME\bin\javap.exe" -verbose -classpath target\classes com.example.learningassistant.action.BaseApiAction | Select-String 'major version'
```

更完整的版本矩阵与迁移说明见 [docs/BASELINE.md](docs/BASELINE.md)。

## 常见问题

### 启动报 `NoClassDefFoundError: javax/servlet/...` 或找不到 Struts 过滤器

当前 Tomcat 不是 9.x。Tomcat 10/11 只提供 Jakarta 命名空间，无法运行本 WAR。
换回 **Tomcat 9.0.x**，并确认 `conf/server.xml` 的端口与 `webapps` 目录。

### `No suitable driver found for jdbc:mysql://...`

确认 WAR 的 `WEB-INF/lib` 里有 `mysql-connector-j-8.0.33.jar`，并且 `DB_URL` 以
`jdbc:mysql://` 开头。不要用 `com.mysql.jdbc.Driver`（旧驱动类）。

### `Access denied for user 'learning'@'localhost'`

用 root 重新执行 `db/mysql/init.sql`，确认创建了 `learning` 账号并授权。
MySQL 的 `localhost` 与 `127.0.0.1` 是不同 host，脚本已同时创建。

### 页面 404 或静态资源 404

确认访问的是 `http://localhost:8080/learning-assistant/`（带末尾斜杠），
并且 `webapps` 下是 `learning-assistant.war`。查看 `$CATALINA_HOME/logs/catalina.*.log`。

### 中文乱码

- 数据库/表必须是 `utf8mb4`；
- JDBC URL 带 `useUnicode=true&characterEncoding=UTF-8`；
- Tomcat 连接器建议加 `URIEncoding="UTF-8"`；
- 源码与前端文件统一 UTF-8。

### 端口 8080 被占用

修改 `$CATALINA_HOME/conf/server.xml` 的 `<Connector port="8080" ...>`，
或用 `netstat -ano | findstr :8080` 找到进程后停止。

## 已知边界

- 单用户、无登录；适合本地学习工作台与课程二次开发骨架。
- 本地演示模式的题库有限；接入真实模型后可覆盖任意主题。
- 当前是请求-响应模式，没有逐字流式输出。
- `db.init=true` 方便课程演示；生产环境建议改为 `false`，由 DBA 管理 DDL。
- 前端不依赖 Node.js / 打包器，直接由 Tomcat 提供静态资源。

## 配对部署验证

本项目已由 **李泽宇**（软工2班，学号 24110741087）于 **2026-12-23** 在自己的
**Windows 11 + JDK 11 + Tomcat 9.0.124 + MySQL 8.0.33** 环境中，按本文档与
[Deploy.md](Deploy.md) 独立完成部署并验证通过：

- 部署方式：`db/mysql/init.sql` 初始化数据库 → `.\mvnw.cmd clean package` 构建 WAR →
  复制 `target/learning-assistant.war` 到 Tomcat 9 的 `webapps` → 启动 Tomcat 9；
- 访问地址：`http://localhost:8080/learning-assistant/`；
- 验证闭环：生成学习路线 → 首页“当前路线”可见 → 完成一次诊断测验并判分。

部署过程中遇到的两个障碍（首次访问 404、JDBC URL 缺少 `allowPublicKeyRetrieval=true`
导致 `PublicKeyRetrieval is not allowed`）及解决过程，记录在仓库的部署验证 issue #6，
评论区有搭档签名“李泽宇 2026-12-23”。

## 文档

- [Deploy.md](Deploy.md)：MySQL 初始化、Tomcat 9 部署、配置、备份、排障
- [API.md](API.md)：接口字段与示例
- [docs/BASELINE.md](docs/BASELINE.md)：课程基线矩阵、合规检查与迁移记录
- [deploy/README.md](deploy/README.md)：本机一键启动/停止脚本
