@echo off
rem ============================================================
rem  ZhiXu AI Learning Studio - start on Tomcat 9
rem  Requires: JAVA_HOME (JDK 8/11), CATALINA_HOME (Tomcat 9.0.x)
rem  Usage:    deploy\start.cmd
rem ============================================================
setlocal enabledelayedexpansion
chcp 65001 >nul

if not defined CATALINA_HOME (
  echo [ERROR] CATALINA_HOME is not set. Point it to Tomcat 9.0.x.
  exit /b 1
)
if not exist "%CATALINA_HOME%\bin\startup.bat" (
  echo [ERROR] Not a Tomcat directory: %CATALINA_HOME%
  exit /b 1
)

set "WAR=%~dp0..\target\learning-assistant.war"
if not exist "%WAR%" (
  echo [ERROR] WAR not found: %WAR%
  echo         Build it first:  mvnw.cmd clean package
  exit /b 1
)

if not defined DB_URL (
  set "DB_URL=jdbc:mysql://127.0.0.1:3306/learning_assistant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
)
if not defined DB_USERNAME set "DB_USERNAME=learning"
if not defined DB_PASSWORD set "DB_PASSWORD=learning123"
if not defined APP_TIME_ZONE set "APP_TIME_ZONE=Asia/Shanghai"

echo [INFO] CATALINA_HOME = "%CATALINA_HOME%"
echo [INFO] WAR           = "%WAR%"
echo [INFO] DB_URL        = "%DB_URL%"

echo [INFO] Copying WAR to webapps...
copy /Y "%WAR%" "%CATALINA_HOME%\webapps\learning-assistant.war" >nul
if errorlevel 1 (
  echo [ERROR] Failed to copy WAR. Is Tomcat running and holding the file?
  exit /b 1
)

echo [INFO] Starting Tomcat 9...
call "%CATALINA_HOME%\bin\startup.bat"

set "URL=http://localhost:8080/learning-assistant/"
set /a tries=0
:wait
set /a tries+=1
powershell -NoProfile -Command "try { $r = Invoke-WebRequest -Uri 'http://localhost:8080/learning-assistant/api/health' -UseBasicParsing -TimeoutSec 3; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }"
if not errorlevel 1 goto ready
if !tries! geq 60 goto failed
timeout /t 1 /nobreak >nul 2>&1
goto wait

:ready
echo [OK] Started in %tries%s: %URL%
start "" "%URL%"
exit /b 0

:failed
echo [ERROR] No healthy response after 60s.
echo         Check %CATALINA_HOME%\logs\catalina.*.log
echo         and   %CATALINA_HOME%\logs\learning-assistant.log
exit /b 1
