# =============================================================================
# MLPD Lobby/Relay server launcher (foreground).
# Put this file next to lobby-server.jar and config.properties.
# =============================================================================
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$jar = Join-Path $PSScriptRoot "lobby-server.jar"
$cfg = Join-Path $PSScriptRoot "config.properties"
$bundledJava = Join-Path $PSScriptRoot "jre\bin\java.exe"

if (-not (Test-Path $jar)) {
    Write-Error "lobby-server.jar not found: $jar"
    exit 1
}

if (Test-Path $bundledJava) {
    $java = $bundledJava
} else {
    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCmd) {
        $java = $javaCmd.Source
    } else {
        $candidates = Get-ChildItem @(
            "C:\Program Files\Microsoft\jdk-*\bin\java.exe",
            "C:\Program Files\Java\jdk-*\bin\java.exe",
            "C:\Program Files\Eclipse Adoptium\jdk-*\bin\java.exe"
        ) -ErrorAction SilentlyContinue | Sort-Object FullName -Descending
        if ($candidates) {
            $java = $candidates[0].FullName
        } else {
            $java = "java"
        }
    }
}

Write-Host "Starting MLPD lobby server..."
Write-Host "  java: $java"
Write-Host "  jar : $jar"
Write-Host "  cfg : $cfg"
# 128 MB heap / SerialGC: the target server only has ~300 MB free RAM.
& $java -Xms32m -Xmx128m -XX:+UseSerialGC -jar $jar --config $cfg
