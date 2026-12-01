# 知序 · AI 学习工作室

> 一个用 **Apache Struts 2** 构建的 Web AI 学习助手框架：会提问、会规划、会测验，也会把学习痕迹留下来。

![知序首页](docs/preview.png)

## 这是什么

知序不是「套一个聊天框」的 Demo，而是一个可继续生长的学习产品骨架：

- **启发式对话**：不直接灌答案，先用问题定位卡点，再给最小提示。
- **费曼式概念拆解**：一句话版本 → 生活类比 → 三步拆解 → 常见误区 → 自测问题。
- **周学习路线**：把目标拆成 1-12 周、可执行、可验收的阶段任务。
- **诊断测验**：3-6 道选择题，即时判分、逐题解析、更新知识掌握度。
- **学习脉搏**：连续学习、周投入、测验正确率、主题掌握度、最近活动。
- **内置使用手册**：在 Demo 内直接查看学习闭环、模式区别、计划与测验读法、AI 配置、快捷键与 FAQ。
- **零密钥可体验**：没有配置模型时自动使用本地演示内容，整条产品链路仍然可用。
- **任意 OpenAI 兼容模型**：OpenAI、DeepSeek、通义、Ollama、vLLM 等只需改环境变量。

## 为什么是 Struts

业务 HTTP 层全部由 **Struts 2 Action** 处理：

```text
浏览器
  │  /api/*  (JSON)
  ▼
StrutsPrepareAndExecuteFilter        ← Apache Struts 2（7.4）
  ▼
ChatAction / PlanGenerateAction / QuizGradeAction ...
  ▼
ChatService / PlanService / QuizService / DashboardService
  ▼
JdbcTemplate + H2        AiClient ──► OpenAI-Compatible API
```

Spring Boot 在这里只承担三件事：内嵌 Tomcat、配置绑定、依赖注入。它**不注册任何业务 Controller**；`/api/*` 的请求在到达 Spring MVC 之前就被 Struts 过滤器接管。前端的静态资源仍由 Spring Boot 直接返回。

## 技术栈

| 层 | 选型 |
|---|---|
| Web / 路由 | Apache Struts 2（7.4.0），JSON Plugin，Spring Plugin |
| 运行时 | Spring Boot 4.1 / 内嵌 Tomcat 11 |
| 数据库 | H2（文件模式，开发期零安装），JdbcTemplate |
| AI | Java 17+ `HttpClient` 调 OpenAI Chat Completions 兼容接口 |
| 前端 | 原生 HTML / CSS / JavaScript，无构建步骤 |
| 测试 | JUnit Jupiter + Spring Boot Test + 真实 HTTP 端到端测试 |

## 快速开始

环境：JDK 17+、Maven（仓库自带 `mvnw`）。

部署到服务器 / 外部 Tomcat / systemd / 数据备份：见 [Deploy.md](Deploy.md)。

```powershell
# Windows PowerShell
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

打开 <http://localhost:8080>。

首次启动会在 `./data/` 下创建文件型 H2；删除 `./data/` 可以重置所有学习记录。

### 不配置模型也能用

`AI_API_KEY` 为空时自动进入「本地演示模式」：

- 对话返回有教学结构的引导内容；
- 学习计划由本地模板生成；
- 测验从内置题库（Java / Spring / 算法 / 机器学习 / 数学 / 英语 / 通用学习法）中抽题；
- 页面右下角与顶栏会明确标注 `本地演示` / `DEMO`。

## 接入真实模型

所有配置都通过环境变量注入，密钥不会发送到浏览器。

### OpenAI

```powershell
$env:AI_BASE_URL="https://api.openai.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="gpt-4o-mini"
.\mvnw.cmd spring-boot:run
```

### DeepSeek

```powershell
$env:AI_BASE_URL="https://api.deepseek.com/v1"
$env:AI_API_KEY=""
$env:AI_MODEL="deepseek-chat"
.\mvnw.cmd spring-boot:run
```

### Ollama（本地模型）

```powershell
$env:AI_BASE_URL="http://127.0.0.1:11434/v1"
$env:AI_API_KEY="ollama"        # 本地服务通常不校验，填一个占位值即可
$env:AI_MODEL="qwen2.5:7b"
.\mvnw.cmd spring-boot:run
```

| 变量 | 默认值 | 说明 |
|---|---|---|
| `AI_BASE_URL` | `https://api.openai.com/v1` | 不含 `/chat/completions` |
| `AI_API_KEY` | 空 | 为空即本地演示模式 |
| `AI_MODEL` | `gpt-4o-mini` | 模型名 |
| `AI_TIMEOUT_SECONDS` | `60` | HTTP 超时 |
| `AI_TEMPERATURE` | `0.7` | 对话温度，计划/测验使用 0.4 |
| `APP_TIME_ZONE` | `Asia/Shanghai` | 学习统计的时区 |
| `SERVER_PORT` | `8080` | 服务端口 |

模型返回异常、超时或 JSON 结构不合法时，计划/测验会自动降级到本地内容，聊天会返回降级提示，不会把整个页面打崩。

## 页面

- **对话**：四种模式（启发导师 / 概念拆解 / 学习规划 / 测验教练），支持 Markdown、复制、追问、最近会话。
- **学习计划**：目标 + 基础 + 每周时长 + 周期 → 周路线时间线、验收成果、练习方式、执行提醒。
- **测验**：主题 + 难度 + 题量 → 逐题作答 → 分数、逐题解析、掌握度回写。
- **学习进度**：连续天数、周投入、正确率、知识地图、最近活动、历史路线。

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
| GET | `/api/bootstrap` | 首页所需的统计、会话、路线、AI 状态 |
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

示例：

```powershell
$body = @{
  mode = "tutor"
  message = "我想理解 Java 的 HashMap 扩容机制"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/chat `
  -ContentType "application/json; charset=utf-8" `
  -Body ([Text.Encoding]::UTF8.GetBytes($body))
```

## 内置使用手册

左侧导航第 5 项「使用手册」就是一份写在 Demo 里的完整手册，包含：五分钟学习闭环、四种模式的选择、计划与测验的读法、统计口径、AI 接入、快捷键、数据位置、FAQ 和开发者速查。

顶栏右上角的 `?` 按钮也可以随时打开。

![内置使用手册](docs/preview-guide.png)

## 目录

```text
src/main/java/com/example/leaningassistent
├── action/          Struts Action：参数读取、统一 JSON、错误状态码
├── ai/              AiClient、PromptLibrary、本地演示内容
├── config/          AppProperties、Struts 过滤器注册
├── domain/          会话、消息、计划、测验等 record
├── repository/      JdbcTemplate 数据访问
├── service/         对话 / 计划 / 测验 / 统计 / API 视图
└── web/             Payload、ApiException、时区工具

src/main/resources
├── static/          index.html / styles.css / app.js / favicon.svg
├── schema.sql       H2 建表
├── struts.xml       Action ↔ URL 映射
└── application.yml  数据源与 AI 配置

src/test/java
├── DemoContentTest
├── LearningApiIntegrationTest   真实 HTTP 经过 Struts 的端到端测试
└── LeaningAssistentApplicationTests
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

## 测试

```powershell
.\mvnw.cmd test
```

包含：

- 本地演示内容的结构测试；
- Spring 上下文启动；
- 通过真实 HTTP 经过 Struts 过滤器，完成 健康检查 → 对话 → 历史 → 计划 → 出题 → 判分 → 统计 的闭环；
- 非法请求返回 JSON + HTTP 400 的边界测试。

## 继续扩展

1. **换数据库**：在 `pom.xml` 加 MySQL 驱动，改 `spring.datasource.*`；Repository 都是 JdbcTemplate，无需改 Action。
2. **加题型**：扩展 `QuizService` 与前端 `renderQuizQuestion`，在 `quiz_set` 中存题型 JSON。
3. **加学习模式**：在 `PromptLibrary.chatSystem` 中加模式规则，在 `app.js` 的 `MODES` 中加按钮即可。
4. **接流式输出**：把 `AiClient.complete` 换成 SSE/流式读取，前端消息气泡增量渲染。
5. **多用户**：为 `chat_session` 等表加 `user_id`，从登录态注入；当前版本是单学习者本地工作台。
6. **生产化**：关闭 `/h2-console`，给 Actuator 加权限，补 CSRF/限流，使用 MySQL/PostgreSQL，并把 H2 换成迁移工具（Flyway/Liquibase）。

## 常见启动问题

### `Database may be already in use` / 端口 8080 被占用

同一个工作区只能运行一个应用实例，因为文件型 H2 会锁定 `./data/leaningassistent.mv.db`。如果你已经用 `java -jar` 启动过，又执行 `mvnw spring-boot:run`，就会出现这个错误。

先停掉占用 8080 的进程，再启动：

```powershell
$conn = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($conn) { Stop-Process -Id $conn.OwningProcess -Force }
```

如果只是想并行开发，给第二个实例换端口和内存库：

```powershell
$env:SERVER_PORT="8081"
$env:SPRING_DATASOURCE_URL="jdbc:h2:mem:dev;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=TRUE"
.\mvnw.cmd spring-boot:run
```

### API Key 泄露了怎么办

不要在 README、截图、Issue 或聊天中粘贴真实 `AI_API_KEY`。一旦它出现在日志或对话里，立即去服务商控制台撤销并重新生成；环境变量只应该在启动进程的终端里设置。

## 已知边界

- 单用户、无登录；适合本地学习工作台与二次开发骨架。
- H2 文件库是开发期选择，不是生产数据库方案。
- 演示模式的测验题库有限；真实模型接入后才能覆盖任意主题。
- 当前是请求-响应模式，没有逐字流式输出。
- `spring.h2.console.enabled=true` 仅用于开发；部署前请关闭。
