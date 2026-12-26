@echo off
cd /d "%~dp0"
if not exist "node_modules\minecraft-protocol" call npm.cmd ci --ignore-scripts
if errorlevel 1 exit /b 1
node launch.js
pause
