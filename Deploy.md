# 部署手册 · 知序 AI 学习工作室

> 固定技术基线：**Java EE 8（javax.servlet）+ Tomcat 9.0.x + JDK 8/11 + Maven + MySQL 8.0.x**。
> 本手册只覆盖这条基线；不要使用 Tomcat 10/11，也不要把依赖升级到 Jakarta EE 9+。

## 0. 部署拓扑

```text
浏览器
  │ http://server:8080/learning-assistant/
  ▼
Tomcat 9.0.x（Servlet 4.0 / javax.servlet）
  ├── 静态资源：index.html / app.js / styles.css / favicon.svg
  └── /api/*：Struts 2.5 → Spring 5.3 → JdbcTemplate
                                   │
                                   ▼
                             MySQL 8.0.x
```

## 1. 环境要求

| 组件 | 要求 | 检查命令 |
|---|---|---|
| JDK | 8 或 11 | `java -version` |
| Maven | 3.8+（仓库自带 `mvnw`） | `mvn -v` / `.\mvnw.cmd -v` |
| MySQL | 8.0.x | `mysql --version` |
| Tomcat | **9.0.x** | `$CATALINA_HOME/bin/version.bat` |
| 端口 | 8080（Tomcat）、3306（MySQL） | `netstat -ano \| findstr :8080` |

> **重要**：Tomcat 10/11 的 API 命名空间与 Tomcat 9 不同，本 WAR 只能运行在 Tomcat 9.x。
> 部署到 Tomcat 10/11 会直接报 `ClassNotFoundException` / `NoClassDefFoundError`。

## 2. 初始化 MySQL 8

### 2.1 建库、建账号

用有建库权限的账号（通常是 root）执行一次：

```powershell
# PowerShell 不支持 < 输入重定向，交给 cmd 执行
cmd /c "mysql -u root -p < db\mysql\init.sql"
```

Linux：

```bash
mysql -u root -p < db/mysql/init.sql
```

脚本内容：

- 创建数据库 `learning_assistant`，字符集 `utf8mb4`，排序规则 `utf8mb4_0900_ai_ci`；
- 创建账号 `learning@localhost` / `learning@127.0.0.1`，密码 `learning123`；
- 授权 `learning_assistant.*`。

生产环境请修改密码，并同步修改 `DB_PASSWORD`。

### 2.2 建表

应用启动时会自动执行 `db/mysql/schema.sql`（`app.properties` 中 `db.init=true`）。
也可以手工执行：

```powershell
cmd /c "mysql -u learning -p learning_assistant < db\mysql\schema.sql"
```

### 2.3 验证

```powershell
mysql -u learning -p -e "SHOW TABLES;" learning_assistant
```

应看到 7 张表：

```text
chat_message
chat_session
learning_event
quiz_attempt
quiz_set
study_plan
topic_progress
```

## 3. 构建 WAR

```powershell
# Windows
.\mvnw.cmd clean package

# Linux / macOS
./mvnw clean package
```

产物：

```text
target/learning-assistant.war
```

构建过程会运行 9 个测试（含嵌入式 Tomcat 9 端到端测试与基线守卫）。
如果只想跳过测试打包（不推荐用于验收）：

```powershell
.\mvnw.cmd clean package -DskipTests
```

## 4. 部署到 Tomcat 9

### 4.1 准备 Tomcat

下载/解压 **Apache Tomcat 9.0.x**，设置 `CATALINA_HOME`：

```powershell
$env:CATALINA_HOME = "D:\apache-tomcat-9.0.124"
```

Linux：

```bash
export CATALINA_HOME=/opt/tomcat9
```

确认：

```powershell
& "$env:CATALINA_HOME\bin\version.bat"
```

输出必须包含 `Server version: Apache Tomcat/9.0.x`。

### 4.2 配置 JDK 与数据库环境变量

Windows：新建/编辑 `$CATALINA_HOME\bin\setenv.bat`：

```bat
set "JAVA_HOME=C:\Program Files\Java\jdk-11"
set "CATALINA_OPTS=-Dfile.encoding=UTF-8"
set "DB_URL=jdbc:mysql://127.0.0.1:3306/learning_assistant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
set "DB_USERNAME=learning"
set "DB_PASSWORD=learning123"
set "APP_TIME_ZONE=Asia/Shanghai"
```

Linux：`$CATALINA_HOME/bin/setenv.sh`：

```bash
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk
export CATALINA_OPTS="-Dfile.encoding=UTF-8"
export DB_URL="jdbc:mysql://127.0.0.1:3306/learning_assistant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
export DB_USERNAME=learning
export DB_PASSWORD=learning123
export APP_TIME_ZONE=Asia/Shanghai
```

> 生产环境不要把密码写进仓库；`setenv.bat` / `setenv.sh` 应在服务器本地维护。

### 4.3 部署 WAR

```powershell
# 停止 Tomcat（如果正在运行）
& "$env:CATALINA_HOME\bin\shutdown.bat"

# 复制 WAR；文件名 learning-assistant.war 决定上下文路径 /learning-assistant
Copy-Item target\learning-assistant.war "$env:CATALINA_HOME\webapps\" -Force

# 启动
& "$env:CATALINA_HOME\bin\startup.bat"
```

Linux：

```bash
$CATALINA_HOME/bin/shutdown.sh
cp target/learning-assistant.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

访问：

```text
http://localhost:8080/learning-assistant/
```

### 4.4 部署为 ROOT（可选）

如果希望直接访问 `http://localhost:8080/`：

1. 把 WAR 改名为 `ROOT.war`；
2. 删除 `webapps/ROOT/` 旧目录（先备份）；
3. 重启 Tomcat。

本项目前端资源使用相对路径，因此 `/learning-assistant` 与 ROOT 两种上下文都能工作。

### 4.5 查看日志

| 日志 | 位置 |
|---|---|
| Tomcat 启动/部署 | `$CATALINA_HOME/logs/catalina.YYYY-MM-DD.log` |
| 应用日志 | `$CATALINA_HOME/logs/learning-assistant.log` |
| 控制台 | `catalina.bat run` / `catalina.sh run` 的终端输出 |

## 5. 配置说明

### 5.1 配置优先级

**JVM 系统属性 > 环境变量 > `src/main/resources/app.properties` 默认值**。

例如：

```powershell
& "$env:CATALINA_HOME\bin\catalina.bat" run `
  "-Ddb.url=jdbc:mysql://127.0.0.1:3307/learning_assistant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true" `
  "-Ddb.username=learning" `
  "-Ddb.password=learning123"
```

### 5.2 数据库

| 变量 | 默认值 |
|---|---|
| `DB_URL` | `jdbc:mysql://127.0.0.1:3306/learning_assistant?...` |
| `DB_USERNAME` | `learning` |
| `DB_PASSWORD` | `learning123` |
| `DB_DRIVER` | `com.mysql.cj.jdbc.Driver` |
| `DB_INIT` | `true` |
| `DB_SCHEMA` | `classpath:db/mysql/schema.sql` |

`DB_INIT=false` 时应用不再执行建表脚本，适合 DBA 管控 DDL 的生产环境。

### 5.3 AI 模型

| 变量 | 默认值 | 说明 |
|---|---|---|
| `AI_BASE_URL` | `https://api.openai.com/v1` | 不含 `/chat/completions` |
| `AI_API_KEY` | 空 | 为空即本地演示模式 |
| `AI_MODEL` | `gpt-4o-mini` | 模型名 |
| `AI_TIMEOUT_SECONDS` | `60` | HTTP 超时 |
| `AI_TEMPERATURE` | `0.7` | 对话温度 |

示例（DeepSeek）：

```powershell
$env:AI_BASE_URL="https://api.deepseek.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="deepseek-chat"
```

示例（Ollama 本地）：

```powershell
$env:AI_BASE_URL="http://127.0.0.1:11434/v1"
$env:AI_API_KEY="ollama"
$env:AI_MODEL="qwen2.5:7b"
```

## 6. Windows 一键脚本

仓库 `deploy/` 提供了封装脚本：

```powershell
$env:CATALINA_HOME = "D:\apache-tomcat-9.0.124"
.\deploy\start.cmd
.\deploy\stop.cmd
```

`start.cmd` 会：

1. 检查 `CATALINA_HOME` 和 `target/learning-assistant.war`；
2. 复制 WAR 到 `webapps`；
3. 调用 Tomcat 9 的 `startup.bat`；
4. 轮询 `/learning-assistant/api/health`，就绪后打开浏览器。

脚本默认连接 `127.0.0.1:3306` 的 `learning_assistant`，可用 `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` 覆盖。

## 7. 数据备份与恢复

### 7.1 备份

```powershell
New-Item -ItemType Directory -Force backup | Out-Null
cmd /c "mysqldump -u learning -p --single-transaction --default-character-set=utf8mb4 learning_assistant > backup\learning_assistant_20261201.sql"
```

### 7.2 恢复

```powershell
cmd /c "mysql -u learning -p --default-character-set=utf8mb4 learning_assistant < backup\learning_assistant_20261201.sql"
```

### 7.3 重置演示数据

```sql
DROP DATABASE learning_assistant;
```

然后重新执行 `db/mysql/init.sql` 和 `db/mysql/schema.sql`，或重启应用让 `DatabaseInitializer` 建表。

## 8. 生产化检查清单

- [ ] JDK 使用 8 或 11，`java -version` 正确；
- [ ] Tomcat 为 **9.0.x**，不是 10/11；
- [ ] MySQL 8，库/表为 `utf8mb4`；
- [ ] `learning` 账号密码已改为强密码，`DB_PASSWORD` 不落在仓库；
- [ ] `DB_INIT=false`，DDL 由发布流程执行；
- [ ] Tomcat 以服务方式运行（Windows 服务 / systemd），配置开机自启；
- [ ] 反向代理（Nginx）只暴露 80/443，Tomcat 8080 仅本机监听；
- [ ] 配置日志轮转与磁盘告警；
- [ ] 关闭不必要的 Tomcat 管理应用（`manager`、`host-manager`）；
- [ ] 备份任务与恢复演练；
- [ ] `AI_API_KEY` 仅放在服务器环境变量，不出现在前端、日志或仓库；
- [ ] 对 `/api/*` 增加限流/鉴权（当前为单用户课程版本）。

## 9. 升级与回滚

### 9.1 升级

```powershell
# 1) 备份数据库
New-Item -ItemType Directory -Force backup | Out-Null
cmd /c "mysqldump -u learning -p --single-transaction --default-character-set=utf8mb4 learning_assistant > backup\before_upgrade.sql"

# 2) 构建新 WAR
.\mvnw.cmd clean package

# 3) 停止 Tomcat，替换 WAR，启动
& "$env:CATALINA_HOME\bin\shutdown.bat"
Copy-Item target\learning-assistant.war "$env:CATALINA_HOME\webapps\" -Force
& "$env:CATALINA_HOME\bin\startup.bat"
```

### 9.2 回滚

保留上一版 `learning-assistant.war`，按同样步骤替换并重启。
数据库变更应使用向后兼容的 `CREATE TABLE IF NOT EXISTS` / `ALTER TABLE`，回滚前先确认。

## 10. 故障排查

### 10.1 `ClassNotFoundException` / `NoClassDefFoundError`（servlet 相关）

99% 是容器版本不对。本项目只支持 **Tomcat 9.x**。
Tomcat 10/11 使用不同的 API 命名空间，无法加载本 WAR。

### 10.2 `No suitable driver found`

- 确认 WAR 的 `WEB-INF/lib` 有 `mysql-connector-j-8.0.33.jar`；
- `DB_URL` 以 `jdbc:mysql://` 开头；
- 驱动类为 `com.mysql.cj.jdbc.Driver`。

### 10.3 `Access denied for user 'learning'@'...'`

```sql
-- 用 root 登录后检查
SELECT user, host FROM mysql.user WHERE user = 'learning';
SHOW GRANTS FOR 'learning'@'localhost';
```

重新执行 `db/mysql/init.sql`，或手工授权：

```sql
GRANT ALL PRIVILEGES ON learning_assistant.* TO 'learning'@'localhost';
FLUSH PRIVILEGES;
```

### 10.4 启动时建表失败

查看 `$CATALINA_HOME/logs/learning-assistant.log`。
常见原因：

- MySQL 未启动 / 端口不对；
- `learning` 账号没有 `CREATE` 权限；
- `DB_URL` 中的 `&` 在 shell 中没有正确引用（Windows 用双引号）。

### 10.5 页面 404

- 确认访问路径带上下文：`/learning-assistant/`；
- 确认 `webapps/learning-assistant.war` 存在且已解压；
- 查看 `catalina.log` 是否有部署失败；
- 如果部署为 ROOT，确认 `webapps/ROOT.war` 且旧 `ROOT/` 已删除。

### 10.6 中文乱码

- 数据库/表 `utf8mb4`；
- JDBC URL 带 `useUnicode=true&characterEncoding=UTF-8`；
- Tomcat Connector 加 `URIEncoding="UTF-8"`；
- 所有源码/前端文件 UTF-8；
- `CATALINA_OPTS` 带 `-Dfile.encoding=UTF-8`。

### 10.7 端口冲突

```powershell
netstat -ano | findstr :8080
```

修改 `$CATALINA_HOME/conf/server.xml` 中 `<Connector port="8080" ...>` 的端口，或停止占用进程。

### 10.8 AI 一直返回演示内容

- `AI_API_KEY` 没有传到 Tomcat 进程（写在 `setenv.bat` / `setenv.sh`，然后重启）；
- `AI_BASE_URL` 填错（不要包含 `/chat/completions`）；
- 查看 `learning-assistant.log` 中的 `AI 服务返回 HTTP ...` 警告；
- 网络/代理不可达时会自动降级，这是预期行为。

## 11. 验收清单

```powershell
# 1) 健康检查
Invoke-RestMethod http://localhost:8080/learning-assistant/api/health

# 2) 首页
Invoke-WebRequest http://localhost:8080/learning-assistant/ -UseBasicParsing

# 3) 完整闭环
$body = @{ mode = "tutor"; message = "我想理解 Java 的 HashMap 扩容机制" } | ConvertTo-Json
$chat = Invoke-RestMethod -Method Post -Uri http://localhost:8080/learning-assistant/api/chat `
  -ContentType "application/json; charset=utf-8" `
  -Body ([Text.Encoding]::UTF8.GetBytes($body))
$chat.data.sessionId

# 4) 数据库落库
mysql -u learning -p -e "SELECT COUNT(*) FROM chat_session;" learning_assistant
```

验收标准：

- `/api/health` 返回 `"status":"ok"`；
- 首页标题为「知序 · AI 学习工作室」；
- 对话、历史、计划、出题、判分、统计全链路 200；
- MySQL 中能看到 `chat_session` / `chat_message` / `study_plan` / `quiz_attempt` 数据；
- 浏览器控制台无 404 静态资源。

## 12. 附录

- 接口字段：[API.md](API.md)
- 基线矩阵与迁移记录：[docs/BASELINE.md](docs/BASELINE.md)
- 项目总览：[README.md](README.md)
