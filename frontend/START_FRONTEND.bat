@echo off
setlocal
cd /d "%~dp0"
echo ============================================================
echo  XaaDir Professional React Frontend
echo ============================================================
where node >nul 2>&1 || (echo ERROR: Node.js is not installed or not in PATH.& pause & exit /b 1)
where npm >nul 2>&1 || (echo ERROR: npm is not installed or not in PATH.& pause & exit /b 1)
if not exist node_modules (
  echo Installing frontend dependencies...
  call npm install
  if errorlevel 1 (echo Dependency installation failed.& pause & exit /b 1)
)
echo Frontend: http://localhost:5173
echo Backend expected: http://localhost:8080
call npm run dev
if errorlevel 1 pause
endlocal
