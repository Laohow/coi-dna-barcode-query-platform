$checks = @(
    @{ Name = "Java"; Command = "java.exe"; VersionArgs = @("-version") },
    @{ Name = "Maven"; Command = "mvn.cmd"; VersionArgs = @("-version") },
    @{ Name = "Node.js"; Command = "node.exe"; VersionArgs = @("--version") },
    @{ Name = "npm"; Command = "npm.cmd"; VersionArgs = @("--version") },
    @{ Name = "MySQL"; Command = "mysql.exe"; VersionArgs = @("--version") }
)

$hasFailure = $false

foreach ($check in $checks) {
    $command = Get-Command $check.Command -ErrorAction SilentlyContinue

    if (-not $command) {
        Write-Host "[MISSING] $($check.Name)" -ForegroundColor Red
        $hasFailure = $true
        continue
    }

    Write-Host "[OK] $($check.Name): $($command.Source)" -ForegroundColor Green
    & $command.Source @($check.VersionArgs) 2>&1 |
        Select-Object -First 2 |
        ForEach-Object { Write-Host "     $_" }
}

if ($hasFailure) {
    throw "One or more required development tools are missing."
}

Write-Host "All required development tools were found." -ForegroundColor Cyan
