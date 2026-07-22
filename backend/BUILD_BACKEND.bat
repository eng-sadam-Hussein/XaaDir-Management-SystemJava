@echo off
setlocal
cd /d "%~dp0"
echo ============================================================
echo  XaaDir Backend - Build Production JAR
echo ============================================================
call mvn clean package
if errorlevel 1 (
  echo.
  echo BACKEND BUILD FAILED
  pause
  exit /b 1
)
echo.
echo BACKEND BUILD PASSED
echo JAR: target\xaadir-backend-1.0.0.jar
pause
endlocal
