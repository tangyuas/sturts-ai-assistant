@echo off
rem ============================================================
rem  ZhiXu AI Learning Studio - stop script
rem  Stops the Java process listening on port 8080 (java/javaw only).
rem ============================================================
setlocal
chcp 65001 >nul

powershell -NoProfile -Command ^
  "$c = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue; " ^
  "if (-not $c) { Write-Host '[OK] Not running.'; exit 0 }; " ^
  "$c | ForEach-Object { " ^
  "  $p = Get-Process -Id $_.OwningProcess -ErrorAction SilentlyContinue; " ^
  "  if ($p -and $p.ProcessName -in @('java','javaw')) { " ^
  "    Stop-Process -Id $p.Id -Force; Write-Host ('[OK] Stopped ' + $p.ProcessName + ' PID ' + $p.Id) } " ^
  "  else { Write-Host ('[SKIP] Port 8080 held by ' + $p.ProcessName + ' PID ' + $p.Id + ' - not ours, left running.') } }"

timeout /t 1 /nobreak >nul 2>&1
exit /b 0
