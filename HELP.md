# 知序 · AI 学习工作室

Java EE 8（javax.servlet）+ Tomcat 9 + JDK 8/11 + Maven + MySQL 8 课程项目。

完整说明见 [README.md](README.md)。

## 最快启动

```powershell
# 1) 初始化 MySQL 8（只做一次）
cmd /c "mysql -u root -p < db\mysql\init.sql"

# 2) 构建 WAR
.\mvnw.cmd clean package

# 3) 部署到 Tomcat 9
Copy-Item target\learning-assistant.war "$env:CATALINA_HOME\webapps\" -Force
& "$env:CATALINA_HOME\bin\startup.bat"
```

打开 <http://localhost:8080/learning-assistant/>。

没有配置 `AI_API_KEY` 时会自动进入本地演示模式，所有页面和接口都可以直接体验。

## 接入真实模型

```powershell
$env:AI_BASE_URL="https://api.deepseek.com/v1"
$env:AI_API_KEY="sk-..."
$env:AI_MODEL="deepseek-chat"
```

Tomcat 进程需要读到这些变量，请写在 `$CATALINA_HOME/bin/setenv.bat` 中。

## 测试

```powershell
.\mvnw.cmd test
```

测试使用 H2（MySQL 模式）和嵌入式 Tomcat 9，不需要本机 MySQL。
