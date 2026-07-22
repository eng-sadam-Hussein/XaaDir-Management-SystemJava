@echo off
setlocal
cd /d "%~dp0"
echo Building XaaDir frontend...
call npm install
if errorlevel 1 (pause & exit /b 1)
call npm run build
if errorlevel 1 (pause & exit /b 1)
echo.
echo BUILD SUCCESS - Production files are in dist\
pause
endlocal
