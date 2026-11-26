@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1 || (echo Java 21 or later is required. & pause & exit /b 1)
if not exist dist\app.jar (call scripts\build.bat || (pause & exit /b 1))
java -jar dist\app.jar
if errorlevel 1 pause
