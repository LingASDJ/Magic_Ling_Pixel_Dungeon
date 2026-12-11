# =============================================================================
# MLPD server READ-ONLY inspection script
# -----------------------------------------------------------------------------
# This script only READS system information and prints a report.
# It does NOT modify files, services, firewall rules, registry or processes.
#
# Usage (on the server, PowerShell as Administrator for full details):
#   powershell -ExecutionPolicy Bypass -File check-server.ps1
#
# To save the report to a file:
#   powershell -ExecutionPolicy Bypass -File check-server.ps1 > C:\Users\Public\mlpd-check.txt
# =============================================================================

$ErrorActionPreference = 'SilentlyContinue'

function Section([string]$name) {
    Write-Output ''
    Write-Output ('=== ' + $name + ' ===')
}

Section 'Basic'
Write-Output ('Time        : ' + (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'))
Write-Output ('Computer    : ' + $env:COMPUTERNAME)
$os = Get-CimInstance Win32_OperatingSystem
if ($os) {
    Write-Output ('OS          : ' + $os.Caption + ' ' + $os.Version + ' build ' + $os.BuildNumber)
    Write-Output ('Uptime      : ' + ((Get-Date) - $os.LastBootUpTime).ToString())
    Write-Output ('RAM free MB : ' + [math]::Round($os.FreePhysicalMemory / 1KB))
}
$cs = Get-CimInstance Win32_ComputerSystem
if ($cs) {
    Write-Output ('CPU logical : ' + $env:NUMBER_OF_PROCESSORS)
    Write-Output ('RAM total MB: ' + [math]::Round($cs.TotalPhysicalMemory / 1MB))
    Write-Output ('Model       : ' + $cs.Manufacturer + ' / ' + $cs.Model)
}

Section 'Disk (local fixed drives)'
Get-CimInstance Win32_LogicalDisk -Filter 'DriveType=3' | ForEach-Object {
    Write-Output ($_.DeviceID + ' total ' + [math]::Round($_.Size / 1GB, 1) + ' GB, free ' + [math]::Round($_.FreeSpace / 1GB, 1) + ' GB')
}

Section 'Java'
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if ($javaCmd) {
    Write-Output ('java in PATH: ' + $javaCmd.Source)
    $javaVersion = & java -version 2>&1
    Write-Output ($javaVersion -join "`n")
} else {
    Write-Output 'java: NOT in PATH'
}
Write-Output ('JAVA_HOME: ' + $env:JAVA_HOME)
$javaDirs = @(
    'C:\Program Files\Java',
    'C:\Program Files\Eclipse Adoptium',
    'C:\Program Files\Microsoft',
    'C:\Program Files\Zulu',
    'C:\Program Files\BellSoft',
    'C:\Java',
    'C:\jdk',
    'C:\jre'
)
foreach ($d in $javaDirs) {
    if (Test-Path $d) {
        Get-ChildItem $d -Directory -ErrorAction SilentlyContinue | ForEach-Object {
            Write-Output ('found dir: ' + $_.FullName)
        }
    }
}

Section 'Listening TCP ports'
$listen = Get-NetTCPConnection -State Listen
if ($listen) {
    $listen | Sort-Object LocalPort | ForEach-Object {
        $proc = Get-Process -Id $_.OwningProcess -ErrorAction SilentlyContinue
        $pname = ''
        if ($proc) { $pname = $proc.ProcessName }
        Write-Output ('{0}:{1}  PID {2}  {3}' -f $_.LocalAddress, $_.LocalPort, $_.OwningProcess, $pname)
    }
} else {
    Write-Output 'Get-NetTCPConnection returned no data (requires PowerShell 3+ / admin).'
}

Section 'Ports 28771 / 28772 status'
foreach ($p in 28771, 28772) {
    $c = Get-NetTCPConnection -State Listen -LocalPort $p -ErrorAction SilentlyContinue
    if ($c) {
        Write-Output ('port ' + $p + ': LISTENING')
    } else {
        Write-Output ('port ' + $p + ': free (not listening)')
    }
}

Section 'Firewall profiles'
Get-NetFirewallProfile | ForEach-Object {
    Write-Output ($_.Name + ': enabled=' + $_.Enabled + ' defaultInbound=' + $_.DefaultInboundAction)
}

Section 'Firewall rules mentioning 28771 / 28772 / MLPD'
$rules = Get-NetFirewallRule -Direction Inbound -ErrorAction SilentlyContinue | Where-Object {
    $_.DisplayName -match '28771|28772|MLPD|mlpd'
}
if ($rules) {
    $rules | ForEach-Object {
        Write-Output ('rule: ' + $_.DisplayName + ' enabled=' + $_.Enabled + ' action=' + $_.Action)
    }
} else {
    Write-Output 'none found (ports are not explicitly allowed by name; check port filters too)'
}

Section 'Top 10 processes by working set'
Get-Process | Sort-Object WS -Descending | Select-Object -First 10 Name, Id, @{n = 'MB'; e = { [math]::Round($_.WS / 1MB) } } | Format-Table -AutoSize | Out-String -Width 200

Section 'Running services (path outside C:\Windows)'
Get-CimInstance Win32_Service -Filter "State='Running'" | Where-Object {
    $_.PathName -and ($_.PathName -notmatch 'C:\\Windows\\')
} | Select-Object Name, DisplayName, PathName | Format-Table -AutoSize | Out-String -Width 300

Section 'Scheduled tasks mentioning MLPD'
$tasks = Get-ScheduledTask -ErrorAction SilentlyContinue | Where-Object { $_.TaskName -match 'MLPD|mlpd' }
if ($tasks) {
    $tasks | Select-Object TaskName, State | Format-Table -AutoSize | Out-String -Width 200
} else {
    Write-Output 'none found'
}

Section 'Candidate directories'
foreach ($d in 'C:\mlpd-server', 'C:\MLPD', 'C:\Program Files\MLPD') {
    if (Test-Path $d) {
        Write-Output ($d + ' EXISTS')
    } else {
        Write-Output ($d + ' absent')
    }
}

Section 'Network adapters'
Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -ne '127.0.0.1' } | ForEach-Object {
    Write-Output ($_.InterfaceAlias + ': ' + $_.IPAddress + '/' + $_.PrefixLength)
}

Section 'Done'
Write-Output 'Read-only inspection finished. No changes were made.'
