# Closes every TrailCraft development client of this checkout that is still running, so that two copies
# never share the run folder (the second one would crash). Called from play.bat before every launch.
# The game also writes its process id and start time to the PID file (see DevInstance.java), but that file
# can be missing after a crash or a quick restart, so scan the command lines as well.
param([string]$PidFile)

$ids = New-Object System.Collections.Generic.List[int]

if ($PidFile -and (Test-Path -LiteralPath $PidFile)) {
    $lines = @(Get-Content -LiteralPath $PidFile -ErrorAction SilentlyContinue)
    $gamePid = 0
    $started = [long]0
    if ($lines.Count -ge 2 -and [int]::TryParse($lines[0], [ref]$gamePid) -and [long]::TryParse($lines[1], [ref]$started)) {
        # The number may belong to another program by now: check the name and the start time too.
        $proc = Get-Process -Id $gamePid -ErrorAction SilentlyContinue
        if ($null -ne $proc -and $proc.ProcessName -match '^javaw?$') {
            $matchesTime = $true
            if ($started -gt 0) {
                $actual = ([DateTimeOffset]$proc.StartTime).ToUnixTimeMilliseconds()
                $matchesTime = [Math]::Abs($actual - $started) -le 5000
            }
            if ($matchesTime) { $ids.Add($gamePid) }
        }
    }
}

# A game started from this checkout keeps the project path in its command line, even when its PID file
# was lost. Only dev clients have clientRunVmArgs/clientRunProgramArgs.
$root = Split-Path -Parent $PSScriptRoot
if ($root) {
    $pattern = [regex]::Escape($root) + '.*clientRun(?:VmArgs|ProgramArgs)\.txt'
    $candidates = Get-CimInstance Win32_Process -ErrorAction SilentlyContinue |
        Where-Object {
            $_.Name -match '^javaw?\.exe$' -and
            $_.CommandLine -and
            $_.CommandLine -match $pattern
        }
    foreach ($candidate in $candidates) {
        if (-not $ids.Contains([int]$candidate.ProcessId)) { $ids.Add([int]$candidate.ProcessId) }
    }
}

if ($ids.Count -eq 0) {
    if ($PidFile) { Remove-Item -LiteralPath $PidFile -ErrorAction SilentlyContinue }
    exit 0
}

Write-Host "The game is already running (PID $($ids -join ', ')), closing it..."
$procs = @()
foreach ($gamePid in $ids) {
    $proc = Get-Process -Id $gamePid -ErrorAction SilentlyContinue
    if ($null -ne $proc) {
        $procs += $proc
        [void]$proc.CloseMainWindow()
    }
}

$deadline = (Get-Date).AddSeconds(30)
while ((Get-Date) -lt $deadline) {
    $alive = @($ids | Where-Object { $null -ne (Get-Process -Id $_ -ErrorAction SilentlyContinue) })
    if ($alive.Count -eq 0) { break }
    Start-Sleep -Milliseconds 500
}

$alive = @($ids | Where-Object { $null -ne (Get-Process -Id $_ -ErrorAction SilentlyContinue) })
if ($alive.Count -gt 0) {
    Write-Host "The game did not close in 30 seconds, stopping it."
    foreach ($gamePid in $alive) {
        Stop-Process -Id $gamePid -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds 2
}

if ($PidFile) { Remove-Item -LiteralPath $PidFile -ErrorAction SilentlyContinue }
