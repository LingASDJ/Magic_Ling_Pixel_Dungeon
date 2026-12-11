# LobbyRelay protocol verification (run on the server or from any host that can reach it)
# Checks: CREATE returns ROOM <code> <dataPort> <resumeToken>; PASSWORD -> PASSWORD_OK;
#         LIST contains the new "locked" field.
param(
    [string]$Target = '127.0.0.1',
    [int]$Port = 28771
)

$ErrorActionPreference = 'Stop'
$script:Failed = 0

function Connect-Srv([string]$hostName, [int]$p) {
    $c = New-Object System.Net.Sockets.TcpClient
    $ar = $c.BeginConnect($hostName, $p, $null, $null)
    if (-not $ar.AsyncWaitHandle.WaitOne(5000)) { throw 'connect timeout' }
    $c.EndConnect($ar)
    $c.NoDelay = $true
    return $c
}
function Send-Line($stream, [string]$line) {
    $bytes = [Text.Encoding]::UTF8.GetBytes($line + "`n")
    $stream.Write($bytes, 0, $bytes.Length)
    $stream.Flush()
}
function Read-Line($stream, [int]$timeoutMs = 3000) {
    $buf = New-Object System.Collections.Generic.List[byte]
    $one = New-Object byte[] 1
    $deadline = (Get-Date).AddMilliseconds($timeoutMs)
    while ((Get-Date) -lt $deadline) {
        if ($stream.DataAvailable) {
            $n = $stream.Read($one, 0, 1)
            if ($n -le 0) { break }
            if ($one[0] -eq 10) { break }
            if ($one[0] -ne 13) { $buf.Add($one[0]) }
        } else { Start-Sleep -Milliseconds 25 }
    }
    return [Text.Encoding]::UTF8.GetString($buf.ToArray())
}
function Check([bool]$ok, [string]$name, [string]$detail) {
    if ($ok) {
        Write-Host ('  PASS  ' + $name + '  ' + $detail) -ForegroundColor Green
    } else {
        Write-Host ('  FAIL  ' + $name + '  ' + $detail) -ForegroundColor Red
        $script:Failed++
    }
}

Write-Host ('LobbyRelay verify: ' + $Target + ':' + $Port)
$hostC = Connect-Srv $Target $Port
$hs = $hostC.GetStream()
Send-Line $hs ('CREATE verify-' + (Get-Random))
$roomLine = Read-Line $hs
Write-Host ('  CREATE -> ' + $roomLine)
$parts = @()
if ($roomLine) { $parts = $roomLine -split ' ' }
Check ($parts.Count -ge 4 -and $parts[0] -eq 'ROOM') 'ROOM with resume token (new jar)' ('fields=' + $parts.Count)

if ($parts.Count -ge 2) {
    $code = $parts[1]
    Send-Line $hs 'PASSWORD verify-probe'
    $passLine = Read-Line $hs
    Write-Host ('  PASSWORD -> ' + $passLine)
    Check ($passLine -eq 'PASSWORD_OK') 'PASSWORD command' $passLine

    Send-Line $hs 'MAXPLAYERS 2'
    $maxLine = Read-Line $hs
    Write-Host ('  MAXPLAYERS -> ' + $maxLine)
    Check ($maxLine -eq 'MAXPLAYERS_OK 2') 'MAXPLAYERS command' $maxLine

    $l = Connect-Srv $Target $Port
    $ls = $l.GetStream()
    Send-Line $ls 'LIST'
    $row = $null
    while ($true) {
        $line = Read-Line $ls
        if ([string]::IsNullOrEmpty($line)) { break }
        if ($line -like ('ROOM ' + $code + ' *')) { $row = $line }
        if ($line -eq 'END') { break }
    }
    $l.Close()
    Write-Host ('  LIST row -> ' + $row)
    $rowParts = @()
    if ($row) { $rowParts = $row -split ' ' }
    Check ($rowParts.Count -ge 6 -and $rowParts[3] -eq '2') 'LIST max players field' ('fields=' + $rowParts.Count)
    Check ($rowParts.Count -ge 6 -and $rowParts[4] -eq '1') 'LIST locked field' ('fields=' + $rowParts.Count)
}

$hostC.Close()
if ($script:Failed -eq 0) {
    Write-Host 'VERIFY OK' -ForegroundColor Green
    exit 0
} else {
    Write-Host ('VERIFY FAILED (' + $script:Failed + ')' ) -ForegroundColor Red
    exit 1
}
