<#
.SYNOPSIS
    Launch a clean, standalone NeoForge 1.21.11 client for load verification.

.DESCRIPTION
    The NetEase build of Minecraft cannot be used for testing: its FancyModLoader is
    patched to talk to the NetEase launcher over a local socket (and it refuses mods
    dropped into mods/ by hand). This script instead replays the NeoForge production
    launch profile that ships in the NetEase instance, but swaps in a *stock*
    FancyModLoader jar, keeps the game directory inside the workspace (so only our
    mod is present) and reuses the official launcher assets read-only.

    Prerequisites (already prepared by tools/prepare-clean-env.ps1):
      .testenv/versions/1.21.11/1.21.11.json   - merged NeoForge launch profile
      .testenv/versions/1.21.11/1.21.11.jar    - vanilla client jar (claimed, not loaded)
      .testenv/mods/*.jar                      - mods under test
      .build/stock/loader-10.0.36.jar          - stock FML loader from BMCLAPI

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File tools/launch-clean.ps1 -Wait
#>
param(
    [string]$ProfileDir = 'D:\netease_minecraft_neoforge',
    [string]$GameDir = '',
    [string]$LoaderJar = '',
    [string]$AssetsDir = 'D:\netease_minecraft_neoforge\assets',
    [string]$LibraryDir = 'D:\netease_minecraft_neoforge\libraries',
    [string]$NativesDir = 'D:\netease_minecraft_neoforge\versions\1.21.11\natives-windows-x86_64',
    [string]$JavaHome = 'C:\Users\Administrator\.gradle\jdks\eclipse_adoptium-21-amd64-windows\jdk-21.0.13.1+2',
    [string]$Username = 'ZenDev',
    [int]$MemoryMb = 4096,
    [switch]$Wait
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $GameDir)   { $GameDir   = Join-Path $root '.testenv' }
if (-not $LoaderJar) { $LoaderJar = Join-Path $root '.build/stock/loader-10.0.36.jar' }

$profile = Join-Path $ProfileDir 'versions\1.21.11\1.21.11.json'
foreach ($p in @($profile, $LoaderJar, (Join-Path $GameDir 'versions\1.21.11\1.21.11.json'))) {
    if (-not (Test-Path $p)) { throw "missing: $p (run tools/prepare-clean-env.ps1 first)" }
}

$json = Get-Content $profile -Raw | ConvertFrom-Json
$jvm = [string]$json.jvm_arguments
if (-not $jvm) { throw 'jvm_arguments missing in launch profile' }

# Swap the NetEase-patched loader for the stock one.
$stockEntry = $LoaderJar -replace '\\', '\'
$jvm = $jvm.Replace('libraries\net\neoforged\fancymodloader\loader\10.0.36\loader-10.0.36.jar', $stockEntry)
if ($jvm -notlike "*$stockEntry*") { throw 'could not substitute stock FML loader into classpath' }

# Keep every native/temp extraction inside the writable game dir; the sandbox denies
# writes to the system temp directory and to the NetEase natives folder.
$tmpDir = Join-Path $GameDir 'tmp'
New-Item -ItemType Directory -Force $tmpDir | Out-Null
$jvm = $jvm.Replace('-Djna.tmpdir=versions\1.21.11\natives-windows-x86_64', "-Djna.tmpdir=$tmpDir")
$jvm = $jvm.Replace('-Dorg.lwjgl.system.SharedLibraryExtractPath=versions\1.21.11\natives-windows-x86_64', "-Dorg.lwjgl.system.SharedLibraryExtractPath=$tmpDir")
$jvm = $jvm.Replace('-Dio.netty.native.workdir=versions\1.21.11\natives-windows-x86_64', "-Dio.netty.native.workdir=$tmpDir")
$jvm = "-Djava.io.tmpdir=`"$tmpDir`" " + $jvm

$gameArgs = @(
    '--username', $Username,
    '--version', '1.21.11',
    '--gameDir', $GameDir,
    '--assetsDir', $AssetsDir,
    '--assetIndex', '29',
    '--uuid', '00000000000000000000000000000001',
    '--accessToken', '0',
    '--clientId', '0',
    '--xuid', '0',
    '--versionType', 'release',
    '--fml.neoForgeVersion', '21.11.45',
    '--fml.mcVersion', '1.21.11',
    '--fml.neoFormVersion', '20251209.172050',
    '--width', '1280',
    '--height', '720'
) -join ' '

$java = Join-Path $JavaHome 'bin\java.exe'
$outLog = Join-Path $GameDir 'logs\launch.out'
$errLog = Join-Path $GameDir 'logs\launch.err'
New-Item -ItemType Directory -Force (Split-Path $outLog -Parent) | Out-Null

# Serialise FML's JiJ extraction: duplicate embedded jars otherwise race on a cold cache.
$args0 = "-Xmx${MemoryMb}m -Djava.util.concurrent.ForkJoinPool.common.parallelism=1 " + $jvm.Trim() + ' ' + $gameArgs

Write-Host "game dir : $GameDir"
Write-Host "loader   : $LoaderJar"
Write-Host "libraries: $LibraryDir"
$proc = Start-Process -FilePath $java -ArgumentList $args0 -WorkingDirectory $ProfileDir `
    -RedirectStandardOutput $outLog -RedirectStandardError $errLog -PassThru
Write-Host "pid      : $($proc.Id)"
if ($Wait) { $proc.WaitForExit(); Write-Host "exit code: $($proc.ExitCode)" }
