@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo ERROR: Maven was not found on PATH.
  echo Install Apache Maven 3.9+ and ensure Java 21 is available.
  pause
  exit /b 1
)
echo ========================================
echo       BERMUDA SQUARE v16
echo ========================================
echo Launching application...
mvn javafx:run
if errorlevel 1 pause
