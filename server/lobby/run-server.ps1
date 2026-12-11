# =============================================================================
# MLPD Lobby/Relay server launcher for Task Scheduler (logs to logs\*.log).
# This script does NOT modify existing programs or services.
# =============================================================================
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$logDir = Join-Path $PSScriptRoot "logs"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$logFile = Join-Path $logDir ("lobby-" + (Get-Date -Format "yyyyMMdd") + ".log")

& (Join-Path $PSScriptRoot "start-server.ps1") *>> $logFile
