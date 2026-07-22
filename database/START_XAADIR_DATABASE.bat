@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title XaaDir Attendance Management System - Database

powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\Install-And-Open-XaaDir.ps1"
set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo.
    echo XaaDir database setup did not finish successfully.
    echo Review the error above and the newest file inside the logs folder.
    echo.
    pause
    exit /b %EXIT_CODE%
)

exit /b 0
