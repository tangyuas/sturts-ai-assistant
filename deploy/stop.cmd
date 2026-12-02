@echo off
rem ============================================================
rem  ZhiXu AI Learning Studio - stop Tomcat 9
rem  Requires: CATALINA_HOME (Tomcat 9.0.x)
rem  Usage:    deploy\stop.cmd
rem ============================================================
setlocal
chcp 65001 >nul

if not defined CATALINA_HOME (
  echo [ERROR] CATALINA_HOME is not set. Point it to Tomcat 9.0.x.
  exit /b 1
)
if not exist "%CATALINA_HOME%\bin\shutdown.bat" (
  echo [ERROR] Not a Tomcat directory: %CATALINA_HOME%
  exit /b 1
)

echo [INFO] Stopping Tomcat 9 at "%CATALINA_HOME%" ...
call "%CATALINA_HOME%\bin\shutdown.bat"
echo [OK] Shutdown request sent.
exit /b 0
