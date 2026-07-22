$ports = @(8081, 5174)

foreach ($port in $ports) {
    $connections = Get-NetTCPConnection `
        -LocalPort $port `
        -State Listen `
        -ErrorAction SilentlyContinue

    foreach ($connection in $connections) {
        $processId = $connection.OwningProcess
        $process = Get-Process -Id $processId -ErrorAction SilentlyContinue

        if ($process) {
            Write-Host "Stopping $($process.ProcessName) (PID $processId) on port $port"
            Stop-Process -Id $processId
        }
    }
}

Write-Host "COI development services stopped."
