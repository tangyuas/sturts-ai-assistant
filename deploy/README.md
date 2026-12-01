# 部署说明 · 知序 AI 学习工作室

> 完整的部署手册（构建、外部 Tomcat、systemd、Nginx、备份、排障）见 [../Deploy.md](../Deploy.md)。本文件只保留本机一键启动/停止的速查。

## 一、日常启动 / 停止

| 操作 | 方式 |
|---|---|
| 启动 | 双击 `deploy\start.cmd`（后台运行，浏览器自动打开 http://localhost:8080） |
| 停止 | 双击 `deploy\stop.cmd`（只停占用 8080 的 java/javaw 进程） |
| 日志 | `logs\app.log` |

启动脚本会先检查 8080 是否已被占用，已占用就直接打开页面，不会重复启动第二个实例
（文件型 H2 会被第二个实例锁定，导致启动失败）。

## 二、构建产物

打包命令：

```powershell
.\mvnw.cmd -B package
```

产物：`target\leaningAssistent-0.0.1-SNAPSHOT.war`（可执行 war，约 34 MB，内含 Tomcat 与全部依赖）。

## 三、运行这个 war 的两种方式

### 1. 直接运行（推荐，和 jar 一样）

```powershell
java -jar target\leaningAssistent-0.0.1-SNAPSHOT.war
```

`deploy\start.cmd` 就是这么启动的，已本机验证可用。

### 2. 部署到外部 Tomcat

把 `leaningAssistent-0.0.1-SNAPSHOT.war` 复制到 Tomcat 的 `webapps\` 目录，
访问 `http://localhost:8080/leaningAssistent-0.0.1-SNAPSHOT/`。

**注意需要 Tomcat 11**：本项目是 Spring Boot 4 / Jakarta EE 11（`jakarta.servlet`），
本机现有的 `D:\apache-tomcat-9.0.124` 是 `javax.servlet`（Servlet 4.0），**无法运行**，
部署会直接报 `ClassNotFoundException: jakarta.servlet.*` 一类的错误。

## 四、接入真实 AI 模型（可选）

默认不配 Key 时走「本地演示模式」，全部功能可用。要接真实模型，在启动前设置环境变量：

```powershell
$env:AI_BASE_URL="https://api.deepseek.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="deepseek-chat"
```

`deploy\start.cmd` 是独立进程启动的，环境变量请在「启动它的那个终端」里设置后运行，
或直接改为在脚本里 `set`。

## 五、数据位置

`data\leaningassistent.mv.db`（文件型 H2）。删除整个 `data\` 目录即可重置全部学习记录。
