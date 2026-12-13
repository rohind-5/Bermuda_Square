@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo ERROR: Maven was not found on PATH.
  pause
  exit /b 1
)
echo Running clean test/compile check...
mvn clean test
if errorlevel 1 (
  echo BUILD FAILED. Read the error above before launching.
  pause
  exit /b 1
)
echo BUILD SUCCESS.
pause
