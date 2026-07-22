$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

Write-Host "============================================================" -ForegroundColor Green
Write-Host " XaaDir Spring Boot Backend" -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Green

if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw "Java is not available in PATH." }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw "Maven is not available in PATH." }

if ([string]::IsNullOrWhiteSpace($env:XAADIR_DB_PASSWORD)) {
    $dbUserForPrompt = $env:XAADIR_DB_USERNAME
    if ([string]::IsNullOrWhiteSpace($dbUserForPrompt)) { $dbUserForPrompt = "postgres" }
    $secure = Read-Host "PostgreSQL password for '$dbUserForPrompt'" -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { $env:XAADIR_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}

$secretFile = Join-Path $root ".xaadir-jwt-secret"
if ([string]::IsNullOrWhiteSpace($env:XAADIR_JWT_SECRET)) {
    if (Test-Path $secretFile) {
        $env:XAADIR_JWT_SECRET = (Get-Content $secretFile -Raw).Trim()
    } else {
        $bytes = New-Object byte[] 64
        $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($bytes) }
        finally { $rng.Dispose() }
        $env:XAADIR_JWT_SECRET = [Convert]::ToBase64String($bytes)
        Set-Content -Path $secretFile -Value $env:XAADIR_JWT_SECRET -NoNewline
        Write-Host "Generated a local JWT secret in .xaadir-jwt-secret" -ForegroundColor Yellow
    }
}

if ([string]::IsNullOrWhiteSpace($env:XAADIR_DB_URL)) { $env:XAADIR_DB_URL = "jdbc:postgresql://127.0.0.1:5433/xaadir_db" }
if ([string]::IsNullOrWhiteSpace($env:XAADIR_DB_USERNAME)) { $env:XAADIR_DB_USERNAME = "postgres" }

Write-Host "Database: $($env:XAADIR_DB_URL)" -ForegroundColor Cyan
Write-Host "Starting API at http://localhost:8080" -ForegroundColor Cyan
Write-Host "Swagger: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
Write-Host ""

mvn spring-boot:run
exit $LASTEXITCODE

