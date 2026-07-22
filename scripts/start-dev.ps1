param(
    [switch]$NoBrowser
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$backendPath = Join-Path $projectRoot "backend"
$frontendPath = Join-Path $projectRoot "frontend"
$dataPath = Join-Path $projectRoot "data\DS-AUSDDP.tsv"
$localConfigPath = Join-Path $PSScriptRoot "local-config.ps1"

Write-Host "COI Analysis Platform - Development Startup" -ForegroundColor Cyan
Write-Host "Project root: $projectRoot"

if (Test-Path -LiteralPath $localConfigPath) {
    . $localConfigPath
    Write-Host "Loaded scripts\local-config.ps1" -ForegroundColor Green
}

if (-not $env:DB_USERNAME) {
    $env:DB_USERNAME = "root"
}

if (-not $env:DB_URL) {
    $env:DB_URL = "jdbc:mysql://localhost:3306/coi_database?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"
}

if (-not $env:DB_PASSWORD) {
    $securePassword = Read-Host "Enter the local MySQL password for $($env:DB_USERNAME)" -AsSecureString
    $credential = New-Object System.Management.Automation.PSCredential($env:DB_USERNAME, $securePassword)
    $env:DB_PASSWORD = $credential.GetNetworkCredential().Password
}

$env:COI_DATA_PATH = $dataPath
$env:SERVER_PORT = "8081"

if (-not (Test-Path -LiteralPath $dataPath)) {
    throw "BOLD data file not found: $dataPath"
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java was not found. Install JDK 21 and add it to PATH."
}

if (-not (Get-Command mvn.cmd -ErrorAction SilentlyContinue)) {
    throw "Maven was not found. Install Maven 3.9+ and add it to PATH."
}

if (-not (Get-Command npm.cmd -ErrorAction SilentlyContinue)) {
    throw "npm was not found. Install Node.js and add it to PATH."
}

if (-not (Test-Path -LiteralPath (Join-Path $frontendPath "node_modules\.bin\vite.cmd"))) {
    Write-Host "Installing frontend dependencies for the first run..." -ForegroundColor Yellow
    Push-Location $frontendPath
    try {
        npm.cmd install
        if ($LASTEXITCODE -ne 0) {
            throw "npm install failed with exit code $LASTEXITCODE"
        }
    }
    finally {
        Pop-Location
    }
}

$backendCommand = "Set-Location -LiteralPath '$backendPath'; mvn.cmd spring-boot:run"
$frontendCommand = "Set-Location -LiteralPath '$frontendPath'; npm.cmd run dev"

Write-Host "Starting query-only Spring Boot on http://localhost:8081 ..." -ForegroundColor Green
Start-Process powershell.exe -ArgumentList @("-NoExit", "-Command", $backendCommand)

Write-Host "Starting query-only Vue on http://localhost:5174 ..." -ForegroundColor Green
Start-Process powershell.exe -ArgumentList @("-NoExit", "-Command", $frontendCommand)

if (-not $NoBrowser) {
    Start-Sleep -Seconds 5
    Start-Process "http://localhost:5174"
}

Write-Host "Development services were launched in two terminal windows." -ForegroundColor Cyan
Write-Host "Close those windows or run scripts\stop-dev.ps1 to stop them."
