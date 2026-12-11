#Requires -RunAsAdministrator
<#
    LobbyRelay update script (room name + room password + LIST locked + RESUME + MAXPLAYERS)
    Target: C:\mlpd-server on 47.109.62.104 (Windows Server 2022)

    Usage (elevated PowerShell):
        powershell -ExecutionPolicy Bypass -File .\update-lobby.ps1
        powershell -ExecutionPolicy Bypass -File .\update-lobby.ps1 -Rollback

    The script:
      1. verifies the SHA-256 of the new lobby-server.jar
      2. stops scheduled task MLPD-Lobby (if present) / our manual java process
      3. backs up the current lobby-server.jar
      4. installs the new jar and (only if missing) config.properties
      5. starts the scheduled task again
      6. checks listening ports and the newest log tail

    It never touches Apache / MySQL / PostgreSQL / FileZilla / Node / HFS.
#>
[CmdletBinding()]
param(
    [string]$PackageDir = $PSScriptRoot,
    [string]$InstallDir = 'C:\mlpd-server',
    [string]$TaskName = 'MLPD-Lobby',
    [switch]$Rollback
)

$ErrorActionPreference = 'Stop'
$ExpectedSha = '220C1ABD4C667297CA6B4895A0228C712A9948AFE0698520D248C10C3EF4629F'
$JarName = 'lobby-server.jar'

function Write-Step([string]$Text) {
    Write-Host ''
    Write-Host ('=== ' + $Text + ' ===') -ForegroundColor Cyan
}

function Get-LobbyTask {
    return Get-ScheduledTask -TaskName $TaskName -ErrorAction SilentlyContinue
}

function Stop-LobbyProcesses {
    $task = Get-LobbyTask
    if ($task) {
        Write-Host ("Stopping scheduled task " + $TaskName + " ...")
        try { Stop-ScheduledTask -TaskName $TaskName -ErrorAction Stop } catch {
            Write-Host ("Stop-ScheduledTask returned: " + $_.Exception.Message) -ForegroundColor Yellow
        }
        Start-Sleep -Seconds 1
    }

    $listeners = @(Get-NetTCPConnection -State Listen -LocalPort 28771, 28772 -ErrorAction SilentlyContinue)
    foreach ($l in $listeners) {
        $proc = Get-CimInstance Win32_Process -Filter ("ProcessId = " + $l.OwningProcess) -ErrorAction SilentlyContinue
        if ($proc -and $proc.CommandLine -and $proc.CommandLine -like ('*' + $JarName + '*')) {
            Write-Host ("Stopping manual lobby process PID " + $l.OwningProcess + " ...")
            Stop-Process -Id $l.OwningProcess -Force
        } elseif ($proc) {
            throw ("Port " + $l.LocalPort + " is still used by PID " + $l.OwningProcess + " (" + $proc.Name + "). Aborting without touching it.")
        }
    }
}

function Start-Lobby {
    $task = Get-LobbyTask
    if ($task) {
        Write-Host ("Starting scheduled task " + $TaskName + " ...")
        Start-ScheduledTask -TaskName $TaskName
    } else {
        Write-Host 'Scheduled task not found. Start the server manually:' -ForegroundColor Yellow
        Write-Host ('  powershell -ExecutionPolicy Bypass -File ' + (Join-Path $InstallDir 'start-server.ps1')) -ForegroundColor Yellow
    }
}

function Show-Status {
    Start-Sleep -Seconds 2
    Write-Step 'Status'
    $listeners = @(Get-NetTCPConnection -State Listen -LocalPort 28771, 28772 -ErrorAction SilentlyContinue)
    foreach ($port in 28771, 28772) {
        $hit = $listeners | Where-Object { $_.LocalPort -eq $port }
        if ($hit) {
            Write-Host ("  port " + $port + ": LISTENING (PID " + $hit[0].OwningProcess + ")") -ForegroundColor Green
        } else {
            Write-Host ("  port " + $port + ": NOT LISTENING") -ForegroundColor Red
        }
    }

    $logDir = Join-Path $InstallDir 'logs'
    if (Test-Path $logDir) {
        $log = Get-ChildItem -Path (Join-Path $logDir 'lobby-*.log') -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1
        if ($log) {
            Write-Host ("  log: " + $log.FullName)
            Get-Content -Path $log.FullName -Tail 10 | ForEach-Object { Write-Host ("    " + $_) }
        }
    }
}

if ($Rollback) {
    Write-Step 'Rollback'
    $backups = @(Get-ChildItem -Path (Join-Path $InstallDir ($JarName + '.bak-*')) -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending)
    if ($backups.Count -eq 0) { throw 'No lobby-server.jar.bak-* backup found.' }
    $backup = $backups[0]
    Write-Host ("Using backup: " + $backup.FullName)
    Stop-LobbyProcesses
    $current = Join-Path $InstallDir $JarName
    if (Test-Path $current) {
        Copy-Item $current (Join-Path $InstallDir ($JarName + '.before-rollback-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))) -Force
    }
    Copy-Item $backup.FullName $current -Force
    Start-Lobby
    Show-Status
    Write-Host 'Rollback finished.' -ForegroundColor Green
    exit 0
}

Write-Step 'Preflight'
$srcJar = Join-Path $PackageDir $JarName
if (-not (Test-Path $srcJar)) { throw ('Missing ' + $srcJar) }
$actualSha = (Get-FileHash -Path $srcJar -Algorithm SHA256).Hash
if ($actualSha -ne $ExpectedSha) {
    throw ('SHA-256 mismatch for ' + $srcJar + ': ' + $actualSha)
}
Write-Host ('  new jar SHA-256 OK: ' + $actualSha) -ForegroundColor Green
if (-not (Test-Path $InstallDir)) {
    New-Item -ItemType Directory -Path $InstallDir | Out-Null
    Write-Host ('  created ' + $InstallDir)
}

$dstJar = Join-Path $InstallDir $JarName
$hadJar = Test-Path $dstJar
Stop-LobbyProcesses

Write-Step 'Install'
if ($hadJar) {
    $backup = $dstJar + '.bak-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
    Copy-Item $dstJar $backup -Force
    Write-Host ('  old jar backed up to ' + $backup)
} else {
    Write-Host '  no existing jar (first install)'
}
Copy-Item $srcJar $dstJar -Force
Write-Host ('  installed ' + $dstJar)

$dstConfig = Join-Path $InstallDir 'config.properties'
$srcConfig = Join-Path $PackageDir 'config.properties'
if ((-not (Test-Path $dstConfig)) -and (Test-Path $srcConfig)) {
    Copy-Item $srcConfig $dstConfig -Force
    Write-Host ('  installed default ' + $dstConfig)
} else {
    Write-Host '  kept existing config.properties (host_grace_seconds defaults to 90)'
}

foreach ($name in @('start-server.ps1', 'run-server.ps1', 'install-task.ps1')) {
    $src = Join-Path $PackageDir $name
    $dst = Join-Path $InstallDir $name
    if ((-not (Test-Path $dst)) -and (Test-Path $src)) {
        Copy-Item $src $dst -Force
        Write-Host ('  installed ' + $dst)
    }
}

Start-Lobby
Show-Status

$verify = Join-Path $PackageDir 'verify-lobby.ps1'
if ((Test-Path $verify) -and (Get-LobbyTask)) {
    Start-Sleep -Seconds 1
    try {
        & powershell -NoProfile -ExecutionPolicy Bypass -File $verify
    } catch {
        Write-Host ('Protocol verification failed: ' + $_.Exception.Message) -ForegroundColor Yellow
    }
}

Write-Host ''
Write-Host 'Update finished. Existing rooms were cleared by the restart.' -ForegroundColor Green
