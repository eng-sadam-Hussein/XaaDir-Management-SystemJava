[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

$Root = Split-Path -Parent $PSScriptRoot
$DatabaseName = 'xaadir_db'
$DatabaseUser = 'postgres'
$DatabaseHost = 'localhost'
$DatabasePort = '5432'
$ExpectedTables = 14
$ExpectedViews = 5
$ExpectedFunctions = 12
$ExpectedRoles = 4
$Timestamp = Get-Date -Format 'yyyyMMdd_HHmmss'
$LogDirectory = Join-Path $Root 'logs'
$BackupDirectory = Join-Path $Root 'backups'
$LogFile = Join-Path $LogDirectory "xaadir_setup_$Timestamp.log"

New-Item -ItemType Directory -Path $LogDirectory -Force | Out-Null
New-Item -ItemType Directory -Path $BackupDirectory -Force | Out-Null

function Write-Step {
    param([string]$Message)
    $line = "[$(Get-Date -Format 'HH:mm:ss')] $Message"
    Write-Host $line -ForegroundColor Cyan
    Add-Content -LiteralPath $LogFile -Value $line
}

function Write-Success {
    param([string]$Message)
    $line = "[$(Get-Date -Format 'HH:mm:ss')] $Message"
    Write-Host $line -ForegroundColor Green
    Add-Content -LiteralPath $LogFile -Value $line
}

function Write-WarningLine {
    param([string]$Message)
    $line = "[$(Get-Date -Format 'HH:mm:ss')] WARNING: $Message"
    Write-Host $line -ForegroundColor Yellow
    Add-Content -LiteralPath $LogFile -Value $line
}

function Find-PostgreSqlBin {
    $command = Get-Command psql.exe -ErrorAction SilentlyContinue
    if ($command) {
        return Split-Path -Parent $command.Source
    }

    $knownVersions = @('18', '17', '16', '15', '14')
    foreach ($version in $knownVersions) {
        $candidate = "C:\Program Files\PostgreSQL\$version\bin"
        if (Test-Path (Join-Path $candidate 'psql.exe')) {
            return $candidate
        }
    }

    $postgresRoot = 'C:\Program Files\PostgreSQL'
    if (Test-Path $postgresRoot) {
        $candidate = Get-ChildItem -LiteralPath $postgresRoot -Directory -ErrorAction SilentlyContinue |
            Sort-Object { try { [version]$_.Name } catch { [version]'0.0' } } -Descending |
            ForEach-Object { Join-Path $_.FullName 'bin' } |
            Where-Object { Test-Path (Join-Path $_ 'psql.exe') } |
            Select-Object -First 1

        if ($candidate) {
            return $candidate
        }
    }

    throw 'PostgreSQL command-line tools were not found. Install PostgreSQL 14 or later with Command Line Tools.'
}

function Invoke-PgCommand {
    param(
        [Parameter(Mandatory = $true)][string]$Executable,
        [Parameter(Mandatory = $true)][string[]]$Arguments,
        [switch]$AllowFailure
    )

    $output = & $Executable @Arguments 2>&1
    $exitCode = $LASTEXITCODE

    if ($null -ne $output) {
        $output | ForEach-Object {
            $text = $_.ToString()
            Write-Host $text
            Add-Content -LiteralPath $LogFile -Value $text
        }
    }

    if (-not $AllowFailure -and $exitCode -ne 0) {
        throw "PostgreSQL command failed with exit code $exitCode."
    }

    return @{ ExitCode = $exitCode; Output = $output }
}

function Invoke-ScalarQuery {
    param(
        [Parameter(Mandatory = $true)][string]$Psql,
        [Parameter(Mandatory = $true)][string]$Database,
        [Parameter(Mandatory = $true)][string]$Sql,
        [switch]$AllowFailure
    )

    $result = & $Psql '-X' '-q' '-h' $DatabaseHost '-p' $DatabasePort '-U' $DatabaseUser '-d' $Database '-tA' '-v' 'ON_ERROR_STOP=1' '-c' $Sql 2>&1
    $exitCode = $LASTEXITCODE

    if ($exitCode -ne 0) {
        if ($AllowFailure) {
            return $null
        }
        $result | ForEach-Object { Add-Content -LiteralPath $LogFile -Value $_.ToString() }
        throw "Database query failed: $Sql"
    }

    if ($null -eq $result) {
        return ''
    }

    return (($result | ForEach-Object { $_.ToString() }) -join "`n").Trim()
}

function Get-DatabaseHealth {
    param([string]$Psql)

    $tableSql = @"
SELECT COUNT(*)
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE'
  AND table_name IN (
      'roles', 'users', 'user_roles', 'teachers', 'students',
      'academic_years', 'terms', 'classes', 'subjects', 'enrollments',
      'teaching_assignments', 'attendance_sessions', 'attendance_records',
      'audit_logs'
  );
"@

    $allTableSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE';"
    $viewSql = "SELECT COUNT(*) FROM information_schema.views WHERE table_schema='public' AND table_name IN ('v_teaching_assignment_details','v_attendance_details','v_student_attendance_summary','v_daily_class_attendance_summary','v_current_enrollments');"
    $functionSql = "SELECT COUNT(DISTINCT routine_name) FROM information_schema.routines WHERE routine_schema='public' AND routine_type='FUNCTION' AND routine_name IN ('set_updated_at','validate_teacher_user','validate_term_dates','validate_enrollment','validate_teaching_assignment','validate_attendance_session','validate_attendance_record','validate_session_submission','audit_table_changes','submit_attendance_session','lock_attendance_session','correct_attendance_record');"
    $roleSql = "SELECT COUNT(*) FROM roles WHERE upper(name) IN ('ADMIN','ACADEMIC_OFFICER','TEACHER','STUDENT');"

    $tables = Invoke-ScalarQuery -Psql $Psql -Database $DatabaseName -Sql $tableSql -AllowFailure
    $allTables = Invoke-ScalarQuery -Psql $Psql -Database $DatabaseName -Sql $allTableSql -AllowFailure
    $views = Invoke-ScalarQuery -Psql $Psql -Database $DatabaseName -Sql $viewSql -AllowFailure
    $functions = Invoke-ScalarQuery -Psql $Psql -Database $DatabaseName -Sql $functionSql -AllowFailure
    $roles = Invoke-ScalarQuery -Psql $Psql -Database $DatabaseName -Sql $roleSql -AllowFailure

    return [pscustomobject]@{
        Tables = if ($tables -match '^\d+$') { [int]$tables } else { 0 }
        AllTables = if ($allTables -match '^\d+$') { [int]$allTables } else { 0 }
        Views = if ($views -match '^\d+$') { [int]$views } else { 0 }
        Functions = if ($functions -match '^\d+$') { [int]$functions } else { 0 }
        Roles = if ($roles -match '^\d+$') { [int]$roles } else { 0 }
    }
}

function Find-PgAdmin {
    $candidates = @(
        'C:\Program Files\PostgreSQL\18\pgAdmin 4\runtime\pgAdmin4.exe',
        'C:\Program Files\PostgreSQL\17\pgAdmin 4\runtime\pgAdmin4.exe',
        'C:\Program Files\PostgreSQL\16\pgAdmin 4\runtime\pgAdmin4.exe',
        'C:\Program Files\PostgreSQL\15\pgAdmin 4\runtime\pgAdmin4.exe',
        'C:\Program Files\PostgreSQL\14\pgAdmin 4\runtime\pgAdmin4.exe',
        'C:\Program Files\pgAdmin 4\runtime\pgAdmin4.exe'
    )

    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) {
            return $candidate
        }
    }

    $searchRoots = @('C:\Program Files\PostgreSQL', 'C:\Program Files\pgAdmin 4')
    foreach ($searchRoot in $searchRoots) {
        if (Test-Path $searchRoot) {
            $found = Get-ChildItem -LiteralPath $searchRoot -Filter 'pgAdmin4.exe' -File -Recurse -ErrorAction SilentlyContinue |
                Select-Object -First 1
            if ($found) {
                return $found.FullName
            }
        }
    }

    return $null
}

function Create-DesktopShortcut {
    param([string]$PgAdminPath)

    try {
        $desktop = [Environment]::GetFolderPath('Desktop')
        if ([string]::IsNullOrWhiteSpace($desktop)) {
            return
        }

        $launcher = Join-Path $Root 'START_XAADIR_DATABASE.bat'
        $shortcutPath = Join-Path $desktop 'XaaDir Database.lnk'
        $shell = New-Object -ComObject WScript.Shell
        $shortcut = $shell.CreateShortcut($shortcutPath)
        $shortcut.TargetPath = $launcher
        $shortcut.WorkingDirectory = $Root
        $shortcut.Description = 'Install, verify, and open the XaaDir PostgreSQL database'
        if ($PgAdminPath) {
            $shortcut.IconLocation = "$PgAdminPath,0"
        }
        $shortcut.Save()
        Write-Success "Desktop shortcut created: $shortcutPath"
    }
    catch {
        Write-WarningLine "Desktop shortcut could not be created: $($_.Exception.Message)"
    }
}

$securePassword = $null
$passwordPointer = [IntPtr]::Zero
$plainPassword = $null

try {
    Clear-Host
    Write-Host '============================================================' -ForegroundColor DarkGreen
    Write-Host ' XaaDir Attendance Management System - One Click Database' -ForegroundColor Green
    Write-Host '============================================================' -ForegroundColor DarkGreen
    Write-Host
    Write-Host 'This launcher will:'
    Write-Host '  1. Find PostgreSQL automatically'
    Write-Host '  2. Verify the postgres login'
    Write-Host '  3. Create xaadir_db when missing'
    Write-Host '  4. Repair an incomplete database after making a backup'
    Write-Host '  5. Install all tables, constraints, indexes, triggers, functions and views'
    Write-Host '  6. Validate the completed database'
    Write-Host '  7. Open pgAdmin 4 automatically'
    Write-Host

    $postgresBin = Find-PostgreSqlBin
    $psql = Join-Path $postgresBin 'psql.exe'
    $createdb = Join-Path $postgresBin 'createdb.exe'
    $dropdb = Join-Path $postgresBin 'dropdb.exe'
    $pgDump = Join-Path $postgresBin 'pg_dump.exe'

    Write-Step "PostgreSQL tools found: $postgresBin"

    $securePassword = Read-Host "Enter the PostgreSQL password for '$DatabaseUser'" -AsSecureString
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    $env:PGPASSWORD = $plainPassword

    Write-Step 'Testing PostgreSQL connection...'
    $test = Invoke-ScalarQuery -Psql $psql -Database 'postgres' -Sql 'SELECT 1;'
    if ($test -ne '1') {
        throw 'PostgreSQL connection test did not return the expected result.'
    }
    Write-Success 'PostgreSQL connection verified.'

    $databaseExists = (Invoke-ScalarQuery -Psql $psql -Database 'postgres' -Sql "SELECT COUNT(*) FROM pg_database WHERE datname='$DatabaseName';") -eq '1'
    $needsInstallation = $true

    if ($databaseExists) {
        Write-Step "Database '$DatabaseName' already exists. Checking completeness..."
        $health = Get-DatabaseHealth -Psql $psql
        Write-Step "Current health: expected_tables=$($health.Tables), all_tables=$($health.AllTables), views=$($health.Views), functions=$($health.Functions), roles=$($health.Roles)"

        $isComplete = $health.Tables -eq $ExpectedTables -and
                      $health.Views -eq $ExpectedViews -and
                      $health.Functions -eq $ExpectedFunctions -and
                      $health.Roles -ge $ExpectedRoles

        if ($isComplete) {
            $needsInstallation = $false
            Write-Success 'The XaaDir database is already complete. No data was deleted.'
        }
        else {
            if ($health.AllTables -gt 0 -and (Test-Path $pgDump)) {
                $backupFile = Join-Path $BackupDirectory "${DatabaseName}_before_repair_$Timestamp.backup"
                Write-Step "Incomplete database detected. Creating safety backup: $backupFile"
                Invoke-PgCommand -Executable $pgDump -Arguments @('-h', $DatabaseHost, '-p', $DatabasePort, '-U', $DatabaseUser, '-d', $DatabaseName, '-F', 'c', '-f', $backupFile) | Out-Null
                Write-Success 'Safety backup completed.'
            }

            Write-WarningLine 'The existing database is incomplete and will be rebuilt automatically.'
            Invoke-PgCommand -Executable $psql -Arguments @('-X', '-h', $DatabaseHost, '-p', $DatabasePort, '-U', $DatabaseUser, '-d', 'postgres', '-v', 'ON_ERROR_STOP=1', '-c', "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='$DatabaseName' AND pid <> pg_backend_pid();") | Out-Null
            Invoke-PgCommand -Executable $dropdb -Arguments @('-h', $DatabaseHost, '-p', $DatabasePort, '-U', $DatabaseUser, '--if-exists', $DatabaseName) | Out-Null
            $databaseExists = $false
        }
    }

    if (-not $databaseExists) {
        Write-Step "Creating database '$DatabaseName'..."
        Invoke-PgCommand -Executable $createdb -Arguments @('-h', $DatabaseHost, '-p', $DatabasePort, '-U', $DatabaseUser, '--owner', $DatabaseUser, '--encoding', 'UTF8', '--template', 'template0', $DatabaseName) | Out-Null
        Write-Success "Database '$DatabaseName' created."
        $needsInstallation = $true
    }

    if ($needsInstallation) {
        $masterSql = Join-Path $Root 'sql\00_RUN_ALL.sql'
        if (-not (Test-Path $masterSql)) {
            throw "Master SQL installer was not found: $masterSql"
        }

        Write-Step 'Installing the complete XaaDir database...'
        Invoke-PgCommand -Executable $psql -Arguments @('-X', '-h', $DatabaseHost, '-p', $DatabasePort, '-U', $DatabaseUser, '-d', $DatabaseName, '-v', 'ON_ERROR_STOP=1', '-f', $masterSql) | Out-Null
        Write-Success 'All database objects were installed.'
    }

    Write-Step 'Running final database health validation...'
    $finalHealth = Get-DatabaseHealth -Psql $psql
    $finalComplete = $finalHealth.Tables -eq $ExpectedTables -and
                     $finalHealth.Views -eq $ExpectedViews -and
                     $finalHealth.Functions -eq $ExpectedFunctions -and
                     $finalHealth.Roles -ge $ExpectedRoles

    $summary = @(
        'XaaDir Database Status',
        '======================',
        "Checked: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
        "Database: $DatabaseName",
        "Host: ${DatabaseHost}:${DatabasePort}",
        "Owner/User: $DatabaseUser",
        "Core tables: $($finalHealth.Tables) / $ExpectedTables",
        "Reporting views: $($finalHealth.Views) / $ExpectedViews",
        "Core functions: $($finalHealth.Functions) / $ExpectedFunctions",
        "Reference roles: $($finalHealth.Roles) / $ExpectedRoles",
        "Status: $(if ($finalComplete) { 'COMPLETE' } else { 'INCOMPLETE' })"
    )
    $statusFile = Join-Path $LogDirectory 'LAST_DATABASE_STATUS.txt'
    Set-Content -LiteralPath $statusFile -Value $summary -Encoding UTF8
    $summary | ForEach-Object { Add-Content -LiteralPath $LogFile -Value $_ }

    if (-not $finalComplete) {
        throw "Final validation failed. Review $LogFile"
    }

    Write-Host
    Write-Host '============================================================' -ForegroundColor DarkGreen
    Write-Success 'XAADIR DATABASE IS COMPLETE AND READY.'
    Write-Host "  Database : $DatabaseName"
    Write-Host "  Tables   : $($finalHealth.Tables)"
    Write-Host "  Views    : $($finalHealth.Views)"
    Write-Host "  Functions: $($finalHealth.Functions)"
    Write-Host "  Log      : $LogFile"
    Write-Host '============================================================' -ForegroundColor DarkGreen

    $pgAdmin = Find-PgAdmin
    Create-DesktopShortcut -PgAdminPath $pgAdmin

    if ($pgAdmin) {
        Write-Step 'Opening pgAdmin 4...'
        Start-Process -FilePath $pgAdmin -WorkingDirectory (Split-Path -Parent $pgAdmin)
        Write-Success 'pgAdmin 4 launched. Open Servers > PostgreSQL 17 > Databases > xaadir_db.'
    }
    else {
        Write-WarningLine 'pgAdmin 4 executable was not found automatically. The database itself is complete.'
        Start-Process explorer.exe -ArgumentList $Root
    }

    Write-Host
    Write-Host 'A desktop shortcut named "XaaDir Database" is available for future one-click use.' -ForegroundColor Green
    Write-Host 'If pgAdmin was already open, right-click Databases and choose Refresh.' -ForegroundColor Yellow
    Write-Host
    Read-Host 'Press Enter to close this setup window'
    exit 0
}
catch {
    $message = $_.Exception.Message
    Add-Content -LiteralPath $LogFile -Value "ERROR: $message"
    Write-Host
    Write-Host '============================================================' -ForegroundColor DarkRed
    Write-Host ' XAADIR DATABASE SETUP FAILED' -ForegroundColor Red
    Write-Host '============================================================' -ForegroundColor DarkRed
    Write-Host $message -ForegroundColor Red
    Write-Host "Log file: $LogFile" -ForegroundColor Yellow
    Write-Host
    exit 1
}
finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
    $plainPassword = $null
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
}
