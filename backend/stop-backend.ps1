$connections = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue

if (-not $connections) {
    Write-Output "8081 端口当前未被占用。"
    exit 0
}

$procIds = $connections | Select-Object -ExpandProperty OwningProcess -Unique

foreach ($procId in $procIds) {
    $process = Get-Process -Id $procId -ErrorAction SilentlyContinue
    if ($process) {
        Write-Output "停止进程: PID=$($process.Id) Name=$($process.ProcessName)"
        Stop-Process -Id $process.Id -Force
    }
}

Start-Sleep -Seconds 2
if (Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue) {
    Write-Output "8081 端口仍被占用，请手动检查。"
    exit 1
}

Write-Output "8081 端口已释放。"
