@echo off
setlocal EnableExtensions
cd /d "%~dp0"

set "SQL_FILE=%~dp0sql\00_RUN_ALL.sql"
if not exist "%SQL_FILE%" (
  powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Add-Type -AssemblyName PresentationFramework; [System.Windows.MessageBox]::Show('SQL file not found:`n%SQL_FILE%','XaaDir Database','OK','Error') | Out-Null"
  exit /b 1
)

set "PGADMIN="
for %%P in (
  "C:\Program Files\PostgreSQL\18\pgAdmin 4\runtime\pgAdmin4.exe"
  "C:\Program Files\PostgreSQL\17\pgAdmin 4\runtime\pgAdmin4.exe"
  "C:\Program Files\PostgreSQL\16\pgAdmin 4\runtime\pgAdmin4.exe"
  "C:\Program Files\PostgreSQL\15\pgAdmin 4\runtime\pgAdmin4.exe"
  "C:\Program Files\PostgreSQL\14\pgAdmin 4\runtime\pgAdmin4.exe"
  "C:\Program Files\pgAdmin 4\runtime\pgAdmin4.exe"
) do (
  if not defined PGADMIN if exist "%%~P" set "PGADMIN=%%~P"
)

if not defined PGADMIN (
  powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Add-Type -AssemblyName PresentationFramework; [System.Windows.MessageBox]::Show('pgAdmin 4 was not found.','XaaDir Database','OK','Error') | Out-Null"
  exit /b 1
)

powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Set-Clipboard -LiteralPath '%SQL_FILE%'"
start "" "%PGADMIN%"
explorer.exe /select,"%SQL_FILE%"

powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Add-Type -AssemblyName PresentationFramework; [System.Windows.MessageBox]::Show('pgAdmin is opening and the SQL file path has been copied.`n`nIn pgAdmin:`n1. Select xaadir_db`n2. Open Query Tool`n3. Press Ctrl+O`n4. Press Ctrl+V, then Enter`n5. Press F5 to Execute`n`nSQL file:`n%SQL_FILE%','XaaDir Database','OK','Information') | Out-Null"

exit /b 0
