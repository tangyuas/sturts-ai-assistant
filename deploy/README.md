# 本机部署脚本 · 知序 AI 学习工作室

> 完整部署手册见 [../Deploy.md](../Deploy.md)。本文件只说明 `deploy/` 下的两个 Windows 脚本。

## 1. 前置条件

| 组件 | 要求 |
|---|---|
| JDK | 8 或 11，`JAVA_HOME` 指向 JDK |
| Tomcat | **9.0.x**，`CATALINA_HOME` 指向 Tomcat 目录 |
| MySQL | 8.0.x，已执行 `db/mysql/init.sql` |
| 构建产物 | `target/learning-assistant.war` |

```powershell
$env:JAVA_HOME    = "C:\Program Files\Java\jdk-11"
$env:CATALINA_HOME = "D:\apache-tomcat-9.0.124"

# 初始化数据库（只做一次；PowerShell 不支持 < 输入重定向，交给 cmd）
cmd /c "mysql -u root -p < db\mysql\init.sql"

# 构建
.\mvnw.cmd clean package
```

## 2. 启动

```powershell
.\deploy\start.cmd
```

脚本会：

1. 校验 `CATALINA_HOME` 与 WAR；
2. 把 `target/learning-assistant.war` 复制到 `%CATALINA_HOME%\webapps\`；
3. 调用 Tomcat 9 的 `startup.bat`；
4. 轮询 `http://localhost:8080/learning-assistant/api/health`，就绪后打开浏览器。

默认数据库连接：

```text
jdbc:mysql://127.0.0.1:3306/learning_assistant
user=learning
password=learning123
```

如果端口/账号不同，先在当前终端设置：

```powershell
$env:DB_URL="jdbc:mysql://127.0.0.1:3307/learning_assistant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="learning"
$env:DB_PASSWORD="learning123"
```

再运行 `start.cmd`。

## 3. 停止

```powershell
.\deploy\stop.cmd
```

## 4. 日志

| 日志 | 位置 |
|---|---|
| Tomcat 启动 | `%CATALINA_HOME%\logs\catalina.*.log` |
| 应用 | `%CATALINA_HOME%\logs\learning-assistant.log` |

## 5. 为什么不是 `java -jar`

本项目是标准 Java EE 8 WAR，**不包含内嵌 Tomcat**，必须部署到外部 **Tomcat 9.0.x**。
不要再尝试 `java -jar learning-assistant.war`，也不要部署到 Tomcat 10/11。

## 6. 验收

```powershell
Invoke-RestMethod http://localhost:8080/learning-assistant/api/health
Invoke-WebRequest  http://localhost:8080/learning-assistant/ -UseBasicParsing
```

健康检查返回 `"status":"ok"`、首页返回 200 即可。
