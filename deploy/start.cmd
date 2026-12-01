@echo off
rem ============================================================
rem  ZhiXu AI Learning Studio - start script
rem  Double-click this file, or run it from a terminal.
rem  The app runs in the background (no console window kept open).
rem ============================================================
setlocal enabledelayedexpansion
chcp 65001 >nul
cd /d "%~dp0.."

set "WAR=target\leaningAssistent-0.0.1-SNAPSHOT.war"
set "URL=http://localhost:8080"

if not exist "%WAR%" (
  echo [ERROR] War not found: %WAR%
  echo         Build it first:  mvnw.cmd -B package
  exit /b 1
)

rem --- already running? -------------------------------------------------
powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
if not errorlevel 1 (
  echo [OK] Already running: %URL%
  start "" "%URL%"
  exit /b 0
)

rem --- locate javaw.exe ------------------------------------------------
set "JAVAW="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" set "JAVAW=%JAVA_HOME%\bin\javaw.exe"
if not defined JAVAW if exist "%USERPROFILE%\.jdks" (
  for /d %%D in ("%USERPROFILE%\.jdks\*") do if not defined JAVAW if exist "%%D\bin\javaw.exe" set "JAVAW=%%D\bin\javaw.exe"
)
if not defined JAVAW for /f "delims=" %%J in ('where javaw 2^>nul') do if not defined JAVAW set "JAVAW=%%J"
if not defined JAVAW (
  echo [ERROR] javaw.exe not found. Install JDK 17+ or set JAVA_HOME.
  exit /b 1
)

if not exist "logs" mkdir "logs"

rem --- start detached --------------------------------------------------
echo [INFO] Java:  %JAVAW%
echo [INFO] Log :  %CD%\logs\app.log
start "zhixu-ai-assistant" "%JAVAW%" -jar "%WAR%" --logging.file.name="%CD%\logs\app.log"

rem --- wait until /api/health answers ----------------------------------
set /a tries=0
:wait
set /a tries+=1
powershell -NoProfile -Command "try { Invoke-WebRequest -Uri '%URL%/api/health' -UseBasicParsing -TimeoutSec 3 | Out-Null; exit 0 } catch { exit 1 }"
if not errorlevel 1 goto ready
if !tries! geq 60 goto failed
timeout /t 1 /nobreak >nul 2>&1
goto wait

:ready
echo [OK] Started in %tries%s: %URL%
start "" "%URL%"
exit /b 0

:failed
echo [ERROR] No response after 60s. Check logs\app.log
exit /b 1
