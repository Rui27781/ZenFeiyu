<#
.SYNOPSIS
    Launch the local NeoForge 1.21.11 client profile (production-style, no Gradle).

.DESCRIPTION
    Reads versions/<Version>/<Version>.json (the NeoForge-patched profile that the
    local launcher already uses: mainClass net.neoforged.fml.startup.Client) and
    replays its jvm_arguments / parameter_arguments with offline credentials.

    Mods are discovered from <GameDir>\mods, so drop .build/ZenFeiyu.jar there first.

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File tools/launch-client.ps1
#>
param(
    [string]$GameDir = 'D:\netease_minecraft_neoforge',
    [string]$Version = '1.21.11',
    [string]$JavaHome = 'C:\Users\Administrator\.gradle\jdks\eclipse_adoptium-21-amd64-windows\jdk-21.0.13.1+2',
    [string]$Username = 'ZenDev',
    [string]$Uuid = '00000000000000000000000000000001',
    [int]$MemoryMb = 4096,
    [string]$OutLog = '',
    [string]$ErrLog = '',
    [switch]$Wait
)
$ErrorActionPreference = 'Stop'

if (-not $OutLog) { $OutLog = Join-Path $GameDir 'logs\zenfeiyu-launch.out' }
if (-not $ErrLog) { $ErrLog = Join-Path $GameDir 'logs\zenfeiyu-launch.err' }

$jsonPath = Join-Path $GameDir "versions\$Version\$Version.json"
if (-not (Test-Path $jsonPath)) { throw "version json not found: $jsonPath" }
$json = Get-Content $jsonPath -Raw | ConvertFrom-Json

$jvm = [string]$json.jvm_arguments
$par = [string]$json.parameter_arguments
if (-not $jvm) { throw 'jvm_arguments missing in version json' }

$par = $par.Replace('${auth_player_name}', $Username).
    Replace('${auth_uuid}', $Uuid).
    Replace('${auth_access_token}', '0').
    Replace('${clientid}', '0').
    Replace('${auth_xuid}', '0')
$par = $par.Replace('--username ZenDev', "--username $Username")

$java = Join-Path $JavaHome 'bin\java.exe'
if (-not (Test-Path $java)) { throw "java not found: $java" }

# NetEase's FancyModLoader extracts duplicate JiJ entries from several mod files in
# parallel; on a cold cache two threads race on the same target and the loser dies
# with AccessDeniedException. Serialising the common pool avoids that race.
$jijFix = '-Djava.util.concurrent.ForkJoinPool.common.parallelism=1'
$args0 = "-Xmx${MemoryMb}m $jijFix " + $jvm.Trim() + ' ' + $par.Trim()

New-Item -ItemType Directory -Force (Split-Path $OutLog -Parent) | Out-Null
$env:JAVA_TOOL_OPTIONS = $null

Write-Host "game dir : $GameDir"
Write-Host "java     : $java"
Write-Host "stdout   : $OutLog"
$proc = Start-Process -FilePath $java -ArgumentList $args0 -WorkingDirectory $GameDir `
    -RedirectStandardOutput $OutLog -RedirectStandardError $ErrLog -PassThru
Write-Host "pid      : $($proc.Id)"

if ($Wait) {
    $proc.WaitForExit()
    Write-Host "exit code: $($proc.ExitCode)"
}
