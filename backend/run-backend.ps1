$env:JAVA_HOME = 'D:\SoftWare\IntelliJ IDEA 2025.3.3\jbr'
$mavenCmd = 'D:\SoftWare\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd'
$existing = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue

if (-not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    throw "未找到 Java：$env:JAVA_HOME\bin\java.exe"
}

if (-not (Test-Path $mavenCmd)) {
    throw "未找到 Maven：$mavenCmd"
}

if ($existing) {
    $procIds = $existing | Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($procId in $procIds) {
        $process = Get-Process -Id $procId -ErrorAction SilentlyContinue
        if ($process) {
            Write-Output "检测到 8081 端口已被占用：PID=$($process.Id) Name=$($process.ProcessName)"
        }
    }
    Write-Output "如果这是旧的后端实例，请先执行 .\stop-backend.ps1 再重启。"
    exit 1
}

& $mavenCmd spring-boot:run
