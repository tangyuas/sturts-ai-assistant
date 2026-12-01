# 部署手册 · 知序 AI 学习工作室

> 项目：`leaningAssistent` 0.0.1-SNAPSHOT
> 技术栈：Spring Boot 4.1.2 + Apache Struts 2 7.4.0 + 内嵌 Tomcat 11 + H2（文件模式）
> 本机验证：Windows 11 / JDK 27（编译目标 Java 17），`java -jar` 启动后 `/api/health`、`/actuator/health`、首页、`/h2-console` 均返回 200（2026-12-01）
> 适用范围：单用户学习工作台、内网服务、单机生产。**当前版本没有登录与多租户**，公网暴露前必须加访问控制，见第 10 节。

---

## 0. 先选一种部署方式

| 方式 | 适用场景 | 入口 | 说明 |
|---|---|---|---|
| **Windows 一键脚本** | 本机日常使用 / 演示 | `deploy\start.cmd` | 后台启动、自动开浏览器、日志落 `logs\app.log` |
| **可执行 war（`java -jar`）** | Linux 服务器、容器、需要自定义参数 | `java -jar target\leaningAssistent-0.0.1-SNAPSHOT.war` | 跨平台，推荐生产使用 |
| **外部 Tomcat 11** | 已有 Tomcat 运维体系，需与其他 war 共存 | 复制到 `webapps\ROOT.war` | **必须 Tomcat 11**，且必须部署为 ROOT，见第 5 节 |
| **systemd + Nginx** | Linux 单机生产 | 第 8 节模板 | 开机自启、反代、HTTPS |

> 以上方式的产物都是同一个 war。区别只在「谁来提供 Servlet 容器」：前两种用 war 内置的 Tomcat，第三种用外部 Tomcat。

---

## 1. 环境要求

| 项 | 要求 | 说明 |
|---|---|---|
| JDK | **17+**（`pom.xml` 中 `java.version=17`） | 建议 17 / 21 LTS；已实测 JDK 27 可正常运行 |
| 构建 | 仓库自带 Maven Wrapper（3.10.0） | 无需预装 Maven，首次构建会联网下载 Maven 与依赖 |
| 端口 | 默认 `8080`，可用 `SERVER_PORT` 覆盖 | 文件型 H2 只允许**单实例**，同一数据目录不能并行启动两个进程 |
| 外部 Tomcat | **11.0.x**（Servlet 6.1 / Jakarta EE 11） | Tomcat 9（`javax.servlet`）与 Tomcat 10.0 均**无法运行**，报 `ClassNotFoundException: jakarta.servlet.*` |
| 磁盘 | war 约 34 MiB + 数据目录 | 依赖全部打进 war，服务器无需额外 jar |
| 内存 | `-Xms256m -Xmx512m` 起步足够 | H2 文件库与 Struts 均很轻 |
| 网络 | 接真实模型时需出网到 `AI_BASE_URL` | 不配 Key 则纯离线运行（本地演示模式） |

---

## 2. 构建

```powershell
# Windows PowerShell
.\mvnw.cmd -B package                 # 含测试
.\mvnw.cmd -B -DskipTests package     # 跳过测试，部署常用
```

```bash
# Linux / macOS
./mvnw -B -DskipTests package
```

产物：

| 路径 | 说明 |
|---|---|
| `target\leaningAssistent-0.0.1-SNAPSHOT.war` | **可执行 war**，实测 35,319,937 字节。内嵌 Tomcat 在 `WEB-INF/lib-provided`，全部依赖在 `WEB-INF/lib` |
| `target\leaningAssistent-0.0.1-SNAPSHOT\` | 解包目录（构建中间产物，不要直接部署） |

注意：

- 本项目 `packaging` 是 `war`，**不产出 jar**；`java -jar` 直接运行这个 war。
- 覆盖 war 之前先停应用：Windows 下运行中的 war 被 JVM 占用，重新构建可能报「文件被另一个进程使用」。
- `pom.xml` 里 `spring-boot-starter-tomcat` 是 `provided`，所以 war 既能 `java -jar` 直接跑，也能丢进外部 Tomcat。

---

## 3. 方式一：Windows 一键脚本

| 操作 | 方式 |
|---|---|
| 启动 | 双击 `deploy\start.cmd`（后台运行，自动打开 <http://localhost:8080>） |
| 停止 | 双击 `deploy\stop.cmd` |
| 日志 | `logs\app.log` |

`start.cmd` 的行为：

1. 检查 `target\leaningAssistent-0.0.1-SNAPSHOT.war` 是否存在，不存在直接报错退出；
2. 检查 8080 是否已被监听，已监听则只打开浏览器，**不重复启动**（否则第二个实例会因 H2 文件锁启动失败）；
3. 依次从 `JAVA_HOME` → `%USERPROFILE%\.jdks\*` → `PATH` 中查找 `javaw.exe`；
4. 用 `start` 脱离控制台启动，并传 `--logging.file.name=<项目>\logs\app.log`；
5. 轮询 `/api/health`，最多 60 秒，成功才打开浏览器；失败提示查看日志。

`stop.cmd` 只结束占用 8080 的 `java` / `javaw` 进程；若端口被其他程序占用，会打印 `[SKIP]` 并保持原样。

**接真实模型时**：环境变量要在「启动它的那个终端」里先设置，脚本会继承：

```powershell
$env:AI_BASE_URL="https://api.deepseek.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="deepseek-chat"
.\deploy\start.cmd
```

---

## 4. 方式二：直接运行可执行 war（推荐）

### 4.1 Windows

```powershell
cd "D:\code\jave EE\sturts-ai-assistant-main"
java -jar target\leaningAssistent-0.0.1-SNAPSHOT.war
```

前台运行，`Ctrl+C` 停止。打开 <http://localhost:8080>。

### 4.2 Linux / macOS

```bash
cd /opt/zhixu
java -jar leaningAssistent-0.0.1-SNAPSHOT.war \
  --server.port=8080 \
  --logging.file.name=/var/log/zhixu/app.log
```

后台常驻（简单版，生产请用第 8 节 systemd）：

```bash
nohup java -Xms256m -Xmx512m -jar /opt/zhixu/leaningAssistent-0.0.1-SNAPSHOT.war \
  --logging.file.name=/var/log/zhixu/app.log >/dev/null 2>&1 &
```

### 4.3 关键：工作目录决定数据位置

H2 的 JDBC URL 是 `jdbc:h2:file:./data/leaningassistent`，**相对于进程工作目录**：

- 在项目根目录启动 → 数据在 `<项目>\data\`；
- 在 `/opt/zhixu` 启动 → 数据在 `/opt/zhixu/data/`；
- 用 `deploy\start.cmd` → 脚本已 `cd /d "%~dp0.."`，数据固定在项目根目录的 `data\`。

生产环境建议用 `SPRING_DATASOURCE_URL` 指定**绝对路径**，避免切换启动目录后「数据消失」：

```bash
export SPRING_DATASOURCE_URL="jdbc:h2:file:/opt/zhixu/data/leaningassistent;MODE=MySQL;DATABASE_TO_LOWER=TRUE"
```

Windows 下绝对路径写法：`jdbc:h2:file:D:/zhixu/data/leaningassistent;MODE=MySQL;DATABASE_TO_LOWER=TRUE`。

---

## 5. 方式三：部署到外部 Tomcat 11

> 本节按 Spring Boot 4 / Jakarta EE 11 的要求编写。本机只有 `D:\apache-tomcat-9.0.124`，未实际部署 Tomcat 11；Tomcat 9 因 `javax` / `jakarta` 不兼容无法运行（见 5.5）。
> war 中已包含 `ServletInitializer`（`SpringBootServletInitializer` 子类），外部容器会自动通过它启动同一个 Spring Boot 应用，无需额外配置。

### 5.1 必须部署为 ROOT（重要）

前端 `index.html` 与 `app.js` 使用**根路径绝对地址**：

- `index.html`：`/favicon.svg`、`/styles.css`、`/app.js`
- `app.js`：7 处 `fetch('/api/...')`（bootstrap、chat、history、plan、plans、quiz、quiz/grade）

因此 war 必须部署在上下文路径 `/`。若按 war 名部署成 `http://host:8080/leaningAssistent-0.0.1-SNAPSHOT/`，页面能打开但**样式与接口全部 404**（`/api/*` 会请求到服务器根路径）。

### 5.2 步骤（Tomcat 11）

```bat
rem Windows（先执行 %CATALINA_HOME%\bin\shutdown.bat 停止 Tomcat）
rmdir /s /q "%CATALINA_HOME%\webapps\ROOT"
copy /y target\leaningAssistent-0.0.1-SNAPSHOT.war "%CATALINA_HOME%\webapps\ROOT.war"
rem 再执行 %CATALINA_HOME%\bin\startup.bat
```

```bash
# Linux（先执行 $CATALINA_HOME/bin/shutdown.sh 停止 Tomcat）
rm -rf "$CATALINA_HOME/webapps/ROOT"
cp target/leaningAssistent-0.0.1-SNAPSHOT.war "$CATALINA_HOME/webapps/ROOT.war"
# 再执行 $CATALINA_HOME/bin/startup.sh
```

启动后访问 <http://localhost:8080/>（**不要**带 war 名）。外部 Tomcat 下 `server.port` 不生效，端口由 Tomcat 的 `conf/server.xml` 决定。

### 5.3 数据目录

外部 Tomcat 下 `user.dir` 是 Tomcat 进程的工作目录（用 `startup` 脚本启动通常是 `%CATALINA_HOME%\bin`），
所以 `./data` 会落到 Tomcat 的 bin 目录。部署前先设置绝对 JDBC URL：

```bat
rem Windows：加到 %CATALINA_HOME%\bin\setenv.bat
set "SPRING_DATASOURCE_URL=jdbc:h2:file:D:/zhixu/data/leaningassistent;MODE=MySQL;DATABASE_TO_LOWER=TRUE"
```

```bash
# Linux：加到 $CATALINA_HOME/bin/setenv.sh
export SPRING_DATASOURCE_URL="jdbc:h2:file:/opt/zhixu/data/leaningassistent;MODE=MySQL;DATABASE_TO_LOWER=TRUE"
```

### 5.4 如果确实需要非根上下文路径

两条路，任选其一：

1. **改前端**：把 `index.html` 的 3 处绝对引用与 `app.js` 的 7 处 `/api/...` 改成相对路径（或加 `<base href>`）。Struts 过滤器与 `struts.xml` 的命名空间都是容器上下文内的相对路径，不需要改。
2. **加一层反代**：让 Nginx 把站点的 `/` 直接代理到 `http://127.0.0.1:8080/`（应用仍以 ROOT 运行），外部感知不到上下文路径。

不推荐直接把 war 改名部署到非根路径，前端会静默失效，排查成本高。

### 5.5 Tomcat 版本错误的样子

Tomcat 9 / 10.0 部署时典型报错：

```text
java.lang.ClassNotFoundException: jakarta.servlet.Filter
java.lang.NoClassDefFoundError: jakarta/servlet/ServletContext
```

原因：本项目编译期依赖 `jakarta.servlet`（Jakarta EE 11），Tomcat 9 还是 `javax.servlet`。换 **Tomcat 11.0.x** 即可。

---

## 6. 配置

### 6.1 环境变量

所有配置都可用环境变量覆盖，密钥不会下发到浏览器。

| 变量 | 默认值 | 说明 |
|---|---|---|
| `AI_BASE_URL` | `https://api.openai.com/v1` | OpenAI 兼容地址，**不含** `/chat/completions` |
| `AI_API_KEY` | 空 | 为空 = 本地演示模式；填了才走真实模型 |
| `AI_MODEL` | `gpt-4o-mini` | 模型名 |
| `AI_TIMEOUT_SECONDS` | `60` | 调用模型的 HTTP 超时 |
| `AI_TEMPERATURE` | `0.7` | 对话温度；计划 / 测验内部固定 0.4 |
| `APP_TIME_ZONE` | `Asia/Shanghai` | 学习统计（连续天数、周投入）的时区 |
| `SERVER_PORT` | `8080` | 监听端口 |
| `SPRING_DATASOURCE_URL` | `jdbc:h2:file:./data/leaningassistent;MODE=MySQL;DATABASE_TO_LOWER=TRUE` | 绝对路径更稳 |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | `sa` / 空 | H2 默认 |
| `SPRING_H2_CONSOLE_ENABLED` | `true` | **生产必须设为 `false`** |
| `MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE` | `health,info` | 生产建议只留 `health` |

### 6.2 配置优先级与外置文件

优先级（高 → 低）：**命令行参数 > 环境变量 > `application.yml`**。

不想把密钥写进命令行（`ps` 可见）时，用外置配置文件：

```bash
java -jar app.war --spring.config.additional-location=optional:file:/etc/zhixu/
# 目录下放 application.yml，或 application-prod.yml + --spring.profiles.active=prod
```

`/etc/zhixu/application.yml` 示例：

```yaml
app:
  ai:
    base-url: https://api.deepseek.com/v1
    api-key: sk-...
    model: deepseek-chat
```

Linux 下记得 `chmod 600 /etc/zhixu/application.yml`。

### 6.3 接入真实模型的三种常见写法

```powershell
# OpenAI
$env:AI_BASE_URL="https://api.openai.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="gpt-4o-mini"
```

```bash
# DeepSeek
export AI_BASE_URL="https://api.deepseek.com/v1"
export AI_API_KEY="sk-..."
export AI_MODEL="deepseek-chat"
```

```bash
# Ollama / vLLM 本地模型（本地服务通常不校验 Key，填占位值）
export AI_BASE_URL="http://127.0.0.1:11434/v1"
export AI_API_KEY="ollama"
export AI_MODEL="qwen2.5:7b"
```

### 6.4 本地演示模式（不配 Key 也能用）

`AI_API_KEY` 为空时自动进入演示模式，整条链路（对话 / 计划 / 测验 / 统计）仍然可用：

- 对话返回有教学结构的本地内容，学习计划由模板生成，测验从内置题库抽题；
- 模型超时、返回非法 JSON 时，计划与测验自动降级到本地内容，不会把页面打崩；
- 页面顶栏与右下角标注 `本地演示` / `DEMO`；
- `/api/health` 中 `ai.mode` 为 `demo`、`label` 为 `本地演示模式`；接入真实模型后为 `live` / `AI 在线`。

---

## 7. 数据、备份与迁移

### 7.1 数据位置

| 路径 | 说明 |
|---|---|
| `data\leaningassistent.mv.db` | H2 主数据文件（会话、消息、计划、题集、成绩、掌握度、学习事件） |
| `data\leaningassistent.trace.db` | H2 跟踪日志，可删 |
| `logs\app.log` | 应用日志（`start.cmd` 或 `--logging.file.name` 指定时） |

数据表：`chat_session`、`chat_message`、`study_plan`、`quiz_set`（题集 24 小时后清理）、`quiz_attempt`、`topic_progress`、`learning_event`。

`data/`、`logs/`、`target/` 均在 `.gitignore` 中，**不会随代码提交**，服务器上需要单独准备目录。

### 7.2 备份 / 恢复 / 重置

H2 文件库运行中会加锁，**不要直接复制正在运行的 `.mv.db`**。

```powershell
# 备份：先停应用，再复制
.\deploy\stop.cmd
New-Item -ItemType Directory -Force backup | Out-Null
Compress-Archive -Path data -DestinationPath "backup\data-$(Get-Date -Format yyyyMMdd-HHmm).zip"

# 恢复：停应用，解压覆盖 data 目录后启动
# 重置：停应用，删除整个 data 目录，下次启动自动重建表
```

```bash
# Linux
systemctl stop zhixu
mkdir -p /backup
tar czf /backup/zhixu-data-$(date +%Y%m%d-%H%M).tgz -C /opt/zhixu data
systemctl start zhixu
```

建议对 `data/` 做每日定时备份，并保留最近 7–14 份。

### 7.3 换成生产数据库（可选）

当前 H2 文件库是开发期选择。换 MySQL / PostgreSQL：

1. `pom.xml` 加对应驱动依赖，重新构建；
2. 设置 `SPRING_DATASOURCE_URL` / `USERNAME` / `PASSWORD`；
3. **同步调整 `schema.sql`**：现有 DDL 是 H2 方言（`CLOB`、`AUTO_INCREMENT`、`CREATE ... IF NOT EXISTS`），MySQL 需改 `TEXT`，PostgreSQL 需改 `TEXT` / `IDENTITY`；
4. 建议改用 Flyway / Liquibase 管理版本，而不是每次启动跑 `schema.sql`（当前 `spring.sql.init.mode=always`）。

---

## 8. Linux 生产部署（systemd + Nginx）

### 8.1 目录与进程

```bash
sudo useradd -r -s /usr/sbin/nologin zhixu
sudo mkdir -p /opt/zhixu /var/log/zhixu /etc/zhixu
sudo cp leaningAssistent-0.0.1-SNAPSHOT.war /opt/zhixu/app.war
sudo chown -R zhixu:zhixu /opt/zhixu /var/log/zhixu
```

`/etc/zhixu/zhixu.env`（创建后执行 `sudo chmod 600 /etc/zhixu/zhixu.env`；systemd 以 root 读取，无需把文件属主改成 `zhixu`）：

```ini
AI_BASE_URL=https://api.deepseek.com/v1
AI_API_KEY=sk-...
AI_MODEL=deepseek-chat
APP_TIME_ZONE=Asia/Shanghai
SPRING_DATASOURCE_URL=jdbc:h2:file:/opt/zhixu/data/leaningassistent;MODE=MySQL;DATABASE_TO_LOWER=TRUE
SPRING_H2_CONSOLE_ENABLED=false
MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE=health
```

`/etc/systemd/system/zhixu.service`：

```ini
[Unit]
Description=ZhiXu AI Learning Studio
After=network-online.target
Wants=network-online.target

[Service]
Type=simple
User=zhixu
Group=zhixu
WorkingDirectory=/opt/zhixu
EnvironmentFile=/etc/zhixu/zhixu.env
ExecStart=/usr/bin/java -Xms256m -Xmx512m -jar /opt/zhixu/app.war --logging.file.name=/var/log/zhixu/app.log
SuccessExitStatus=143
Restart=on-failure
RestartSec=5
LimitNOFILE=65535

[Install]
WantedBy=multi-user.target
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now zhixu
sudo systemctl status zhixu
sudo journalctl -u zhixu -f          # 或 tail -f /var/log/zhixu/app.log
```

> `WorkingDirectory=/opt/zhixu` 保证 `./data` 落在 `/opt/zhixu/data`；再配合上面的绝对 JDBC URL 双保险。

### 8.2 Nginx 反向代理

```nginx
server {
    listen 80;
    server_name zhixu.example.com;

    # 请求体上限：应用侧 MAX_BODY_BYTES = 1,000,000
    client_max_body_size 1m;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_http_version 1.1;

        proxy_set_header Host              $host;
        proxy_set_header X-Real-IP         $remote_addr;
        proxy_set_header X-Forwarded-For   $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # AI 调用默认超时 60s，读超时留足余量
        proxy_connect_timeout 10s;
        proxy_read_timeout    90s;
        proxy_send_timeout    90s;
    }
}
```

说明：

- 应用是**请求-响应**模式，没有 SSE / 流式输出，因此 Nginx 默认的响应缓冲不影响功能。
- 上 HTTPS 用 `certbot --nginx` 即可；应用本身不处理 TLS。
- 若 `AI_TIMEOUT_SECONDS` 调到 120，`proxy_read_timeout` 要同步调大，否则网关先断。

---

## 9. Docker（可选，仓库未内置 Dockerfile）

需要容器化时自建镜像，示例 `Dockerfile`（放在项目根目录）：

```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/leaningAssistent-0.0.1-SNAPSHOT.war app.war
ENV APP_TIME_ZONE=Asia/Shanghai
EXPOSE 8080
VOLUME ["/app/data"]
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "/app/app.war"]
```

```bash
docker build -t zhixu:0.0.1 .
docker run -d --name zhixu -p 8080:8080 \
  -v /srv/zhixu/data:/app/data \
  -e AI_BASE_URL=https://api.deepseek.com/v1 \
  -e AI_API_KEY=sk-... \
  -e AI_MODEL=deepseek-chat \
  zhixu:0.0.1
```

注意：容器内 `WORKDIR /app` 对应数据卷 `/app/data`；一个数据卷只能挂一个实例（H2 文件锁）。

---

## 10. 生产化检查清单

发布到公网前逐项确认：

- [ ] `SPRING_H2_CONSOLE_ENABLED=false`（默认 `true`，任何人都能访问 `/h2-console` 操作数据库）
- [ ] Actuator 只暴露 `health`，并把 `management.endpoint.health.show-details` 设为 `never`（默认 `always` 会暴露磁盘路径、DB 组件等信息）
- [ ] **加访问控制**：本项目无登录、无 CSRF、无速率限制。公网必须套反向代理 Basic Auth、VPN、IP 白名单，或在网关层接入 SSO；否则任何访问者都能读写全部学习记录并消耗你的 AI 额度
- [ ] HTTPS 终结在 Nginx / 网关
- [ ] `AI_API_KEY` 只放环境变量或 600 权限的配置文件，**不要**写在命令行、README、截图、Issue 里；泄露后立即到服务商控制台吊销
- [ ] `data/` 定时备份，磁盘与日志做监控
- [ ] JVM 内存与日志轮转：Spring Boot 默认文件日志单文件 10 MB、保留 7 天；需要更细策略时加 `logback-spring.xml`
- [ ] 单实例约束：文件型 H2 同目录只能跑一个进程
- [ ] 时区确认为 `Asia/Shanghai`（或实际业务时区），否则「连续学习天数」会错位
- [ ] 升级前备份 `data/` 与旧 war

---

## 11. 部署验收

### 11.1 命令行验收

```powershell
# Windows（注意用 curl.exe，避免 PowerShell 把 curl 当 Invoke-WebRequest 别名）
curl.exe -s http://127.0.0.1:8080/api/health
curl.exe -s http://127.0.0.1:8080/actuator/health
curl.exe -s -o NUL -w "%{http_code}" http://127.0.0.1:8080/
```

`/api/health` 期望输出（实测，演示模式）：

```json
{
  "ok": true,
  "data": {
    "status": "ok",
    "service": "leaningAssistent",
    "time": "2026-12-01T17:00:31.698+08:00",
    "ai": { "mode": "demo", "model": "本地演示引擎", "provider": "demo", "label": "本地演示模式" }
  }
}
```

接入真实模型后：`"mode": "live"`，`"model"` 为实际模型名，`"label": "AI 在线"`。

`/actuator/health` 期望 `"status": "UP"`（含 `db`、`diskSpace`、`livenessState`、`readinessState` 等组件）。生产设 `show-details=never` 后只返回 `{"status":"UP"}`。

首页期望 HTTP 200；`/h2-console` 在未关闭时返回 200。

### 11.2 接口冒烟

```powershell
$body = @{
  mode    = "tutor"
  message = "我想理解 Java 的 HashMap 扩容机制"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/chat `
  -ContentType "application/json; charset=utf-8" `
  -Body ([Text.Encoding]::UTF8.GetBytes($body))
```

期望 `ok=true` 且 `data.reply` 非空、`data.sessionId` 有值。

### 11.3 页面验收

- [ ] 首页正常加载样式（说明 `/styles.css`、`/app.js` 路径正确）
- [ ] 对话：四种模式各发一条，能返回内容并出现在「最近会话」
- [ ] 学习计划：填写目标 → 生成周路线
- [ ] 测验：出题 → 作答 → 判分 → 逐题解析
- [ ] 学习进度：连续天数、周投入、正确率有数据
- [ ] 右上角 `?` 打开内置使用手册

---

## 12. 升级与回滚

**升级**

1. 停应用（`deploy\stop.cmd` / `systemctl stop zhixu`）；
2. 备份 `data/` 与当前 war（建议按版本命名保留，如 `app-0.0.1.war`）；
3. 构建新 war 并覆盖；
4. 启动，按第 11 节验收。

**回滚**

1. 停应用；
2. 换回旧 war；
3. 若新版本改过表结构，同时恢复旧 `data/` 备份（`schema.sql` 只有 `CREATE TABLE IF NOT EXISTS`，不会自动降级或删列）；
4. 启动并验收。

---

## 13. 故障排查

| 现象 | 原因 | 处理 |
|---|---|---|
| `Database may be already in use: ./data/leaningassistent` | 同一数据目录已有实例运行（文件型 H2 加锁） | `deploy\stop.cmd` 停掉旧进程；或改用不同数据目录 |
| 端口 8080 被占用，启动失败 | 已有服务监听 | `Get-NetTCPConnection -LocalPort 8080 -State Listen` 查 PID；或 `SERVER_PORT=8081` 换端口 |
| 构建报「war 文件被另一个进程使用」 | 应用正从该 war 运行 | 先停应用再打包 |
| Tomcat 部署报 `ClassNotFoundException: jakarta.servlet.*` | Tomcat 9 / 10.0，`javax` 与 `jakarta` 不兼容 | 换 Tomcat 11.0.x |
| 页面能开但无样式、接口全 404 | 部署在非根上下文路径 | 改为 `ROOT.war`，或见 5.4 |
| 页面白屏、`/app.js` 404 | 同上（绝对路径） | 同上 |
| 重启后数据「没了」 | 启动目录变了，`./data` 落到别处 | 用 `SPRING_DATASOURCE_URL` 指定绝对路径 |
| `/api/health` 一直不返回 | 启动慢 / 端口不对 / 数据锁 | 看 `logs\app.log` 是否有 `Started LeaningAssistentApplication` 与 `Tomcat started on port` |
| 页面提示「服务开小差了」 | Action 内部异常（AI 超时、JSON 非法） | 查 `logs\app.log` 堆栈；计划/测验会自动降级，聊天返回降级提示 |
| `ai.mode` 一直是 `demo` | `AI_API_KEY` 为空或没传进进程 | 在启动进程的终端 `echo $env:AI_API_KEY` 确认；`start.cmd` 需在设置变量的同一终端运行 |
| 中文乱码 | 终端编码 GBK，请求体未按 UTF-8 发送 | 用 `[Text.Encoding]::UTF8.GetBytes($body)`；`chcp 65001`；应用内部统一 UTF-8 |
| 连续学习天数 / 周统计错位 | 时区不对 | 设 `APP_TIME_ZONE=Asia/Shanghai` |
| 公网被人白嫖 AI 额度 | 无登录、无鉴权 | 立即下线或加反代认证；轮换 Key（见第 10 节） |

---

## 14. 附录

### 14.1 API 速查

统一信封 `{"ok":true,"data":{}}`；错误 `{"ok":false,"code":"BAD_REQUEST","error":"..."}`。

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
| GET | `/actuator/health` | Spring Boot 健康检查 |

`mode`：`tutor` / `explain` / `plan` / `quiz`；`level`：`beginner` / `basic` / `intermediate` / `advanced`；`difficulty`：`easy` / `medium` / `hard`。

### 14.2 目录速查

```text
.
├── Deploy.md                     ← 本文档
├── README.md                     ← 产品与开发说明
├── deploy/
│   ├── start.cmd                 ← Windows 后台启动 + 健康检查
│   ├── stop.cmd                  ← 只停 8080 上的 java/javaw
│   └── README.md                 ← 简版部署说明
├── data/                         ← H2 数据（运行时生成，勿提交）
├── logs/                         ← 运行日志（运行时生成，勿提交）
├── src/main/resources/
│   ├── application.yml           ← 数据源、AI、Actuator 配置
│   ├── schema.sql                ← H2 建表（幂等）
│   ├── struts.xml                ← Action ↔ URL 映射
│   └── static/                   ← index.html / app.js / styles.css
├── src/main/java/.../ServletInitializer.java  ← 外部 Tomcat 部署入口
└── target/
    └── leaningAssistent-0.0.1-SNAPSHOT.war    ← 部署产物
```

### 14.3 变更记录

| 日期 | 内容 |
|---|---|
| 2026-12-01 | 初版：三种部署方式、配置、数据备份、systemd/Nginx、验收与排障 |
