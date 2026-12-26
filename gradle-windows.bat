@echo off
setlocal
if not exist "%~dp0work" mkdir "%~dp0work"
set "JAVA_TOOL_OPTIONS=%JAVA_TOOL_OPTIONS% "-Djdk.net.unixdomain.tmpdir=%~dp0work""
call "%~dp0gradlew.bat" --no-daemon %*
exit /b %errorlevel%
