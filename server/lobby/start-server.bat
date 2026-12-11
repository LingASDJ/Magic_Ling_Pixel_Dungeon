@echo off
chcp 65001 >nul
cd /d "%~dp0"
set "JAVA=%~dp0jre\bin\java.exe"
if not exist "%JAVA%" set "JAVA=java"
echo Starting MLPD lobby server...
"%JAVA%" -Xms32m -Xmx128m -XX:+UseSerialGC -jar "%~dp0lobby-server.jar" --config "%~dp0config.properties"
echo.
echo Server stopped. Press any key to close.
pause >nul
