param(
    [string]$DatabaseName = "coi_database",
    [string]$DatabaseUser = "root"
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$dumpPath = Join-Path $projectRoot "database\coi_database.sql"

if (-not (Test-Path -LiteralPath $dumpPath)) {
    throw "Database dump not found: $dumpPath"
}

$mysqlCommand = Get-Command mysql.exe -ErrorAction SilentlyContinue

if (-not $mysqlCommand) {
    $mysqlCommand = Get-ChildItem `
        -Path "C:\Program Files\MySQL" `
        -Recurse `
        -Filter "mysql.exe" `
        -ErrorAction SilentlyContinue |
        Select-Object -First 1
}

if (-not $mysqlCommand) {
    throw "mysql.exe was not found. Install MySQL 8 and add its bin directory to PATH."
}

$mysqlExe = if ($mysqlCommand.Source) {
    $mysqlCommand.Source
} else {
    $mysqlCommand.FullName
}

$securePassword = Read-Host "Enter the MySQL password for $DatabaseUser" -AsSecureString
$credential = New-Object System.Management.Automation.PSCredential($DatabaseUser, $securePassword)
$plainPassword = $credential.GetNetworkCredential().Password
$oldMysqlPassword = $env:MYSQL_PWD

try {
    $env:MYSQL_PWD = $plainPassword

    Write-Host "Creating database $DatabaseName if necessary..." -ForegroundColor Cyan
    & $mysqlExe `
        -u $DatabaseUser `
        --default-character-set=utf8mb4 `
        -e "CREATE DATABASE IF NOT EXISTS $DatabaseName CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"

    if ($LASTEXITCODE -ne 0) {
        throw "Failed to create database. mysql.exe returned $LASTEXITCODE."
    }

    $mysqlDumpPath = $dumpPath.Replace('\', '/')

    Write-Host "Importing database dump. This can take a moment..." -ForegroundColor Cyan
    & $mysqlExe `
        -u $DatabaseUser `
        --default-character-set=utf8mb4 `
        $DatabaseName `
        -e "source $mysqlDumpPath"

    if ($LASTEXITCODE -ne 0) {
        throw "Database import failed. mysql.exe returned $LASTEXITCODE."
    }

    Write-Host "Database import completed successfully." -ForegroundColor Green
}
finally {
    if ($null -eq $oldMysqlPassword) {
        Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    } else {
        $env:MYSQL_PWD = $oldMysqlPassword
    }

    $plainPassword = $null
}
