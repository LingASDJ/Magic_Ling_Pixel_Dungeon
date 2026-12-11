# =============================================================================
# Create an auto-start Scheduled Task for the MLPD lobby server.
# -----------------------------------------------------------------------------
# Run this ONLY on the server, as Administrator, and ONLY after the owner has
# approved adding a new task. It does not modify existing programs/services.
#
#   powershell -ExecutionPolicy Bypass -File install-task.ps1
#
# To remove:
#   Unregister-ScheduledTask -TaskName "MLPD-Lobby" -Confirm:$false
# =============================================================================
$ErrorActionPreference = "Stop"

$root = $PSScriptRoot
$taskName = "MLPD-Lobby"
$runScript = Join-Path $root "run-server.ps1"

if (-not (Test-Path $runScript)) {
    Write-Error "run-server.ps1 not found: $runScript"
    exit 1
}

$action = New-ScheduledTaskAction `
    -Execute "powershell.exe" `
    -Argument "-NoProfile -ExecutionPolicy Bypass -File `"$runScript`""

$trigger = New-ScheduledTaskTrigger -AtStartup

$settings = New-ScheduledTaskSettingsSet `
    -AllowStartIfOnBatteries `
    -DontStopIfGoingOnBatteries `
    -StartWhenAvailable `
    -RestartCount 3 `
    -RestartInterval (New-TimeSpan -Minutes 1)

Register-ScheduledTask `
    -TaskName $taskName `
    -Action $action `
    -Trigger $trigger `
    -Settings $settings `
    -RunLevel Highest `
    -User "SYSTEM" `
    -Force | Out-Null

Write-Host "Scheduled task '$taskName' created."
Write-Host "Start it now: Start-ScheduledTask -TaskName '$taskName'"
Write-Host "Check status: Get-ScheduledTask -TaskName '$taskName'"
Write-Host "Remove it:    Unregister-ScheduledTask -TaskName '$taskName' -Confirm:`$false"
