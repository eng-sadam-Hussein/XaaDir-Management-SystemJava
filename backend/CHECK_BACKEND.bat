@echo off
setlocal
cd /d "%~dp0"
echo ============================================================
echo  XaaDir Backend - Compile and Test
echo ============================================================
call mvn clean test
if errorlevel 1 (
  echo.
  echo BACKEND CHECK FAILED
  pause
  exit /b 1
)
echo.
echo BACKEND CHECK PASSED
pause
endlocal
