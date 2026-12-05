<#
.SYNOPSIS
    Pre-seed the FancyModLoader Jar-in-Jar cache for the NetEase-patched loader.

.DESCRIPTION
    The NetEase build of FancyModLoader extracts every embedded JiJ jar into
    <game>\.cache\jij\<sha256>\<name>.jar on first launch. Several mods embed the
    same libraries (e.g. heypixel and neoforge both ship MixinExtras, heypixel and
    cloth-config both ship cloth-config-coremods), so two discovery threads race on
    the same target and the loser dies with AccessDeniedException, aborting startup.

    This script walks every jar that can contribute JiJ entries (mods folder,
    neoforge universal, FML loader/earlydisplay, patched client) plus nested JiJ
    jars, computes the SHA-256 the loader would compute and writes the jar to its
    final cache path. With every target already present FML skips extraction
    entirely and the race disappears.

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File tools/seed-jij-cache.ps1
#>
param(
    [string]$GameDir = 'D:\netease_minecraft_neoforge',
    [string]$LibRoot = 'D:\netease_minecraft_neoforge\libraries'
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$cache = Join-Path $GameDir '.cache\jij'
New-Item -ItemType Directory -Force $cache | Out-Null

$sha = [System.Security.Cryptography.SHA256]::Create()
$script:seeded = 0
$script:existing = 0

function Seed-Stream {
    param([System.IO.Stream]$Stream, [string]$Label, [int]$Depth)
    if ($Depth -gt 8) { return }
    $zip = New-Object System.IO.Compression.ZipArchive -ArgumentList $Stream, ([System.IO.Compression.ZipArchiveMode]::Read), $true
    try {
        $meta = $zip.Entries | Where-Object { $_.FullName -eq 'META-INF/jarjar/metadata.json' } | Select-Object -First 1
        if (-not $meta) { return }
        $reader = New-Object System.IO.StreamReader($meta.Open())
        $json = $reader.ReadToEnd() | ConvertFrom-Json
        $reader.Close()
        foreach ($jar in @($json.jars)) {
            if (-not $jar.path) { continue }
            $entry = $zip.GetEntry($jar.path)
            if (-not $entry) { continue }
            $ms = New-Object System.IO.MemoryStream
            $s = $entry.Open()
            $s.CopyTo($ms)
            $s.Close()
            $bytes = $ms.ToArray()
            $hashBytes = $sha.ComputeHash($bytes)
            $hex = ($hashBytes | ForEach-Object { $_.ToString('x2') }) -join ''
            $name = [System.IO.Path]::GetFileName($jar.path)
            $dir = Join-Path $cache $hex
            New-Item -ItemType Directory -Force $dir | Out-Null
            $target = Join-Path $dir $name
            if (Test-Path $target) {
                $script:existing++
            } else {
                [System.IO.File]::WriteAllBytes($target, $bytes)
                $script:seeded++
            }
            # recurse into the embedded jar for nested JiJ entries
            $inner = New-Object System.IO.MemoryStream -ArgumentList (,$bytes)
            Seed-Stream -Stream $inner -Label "$Label!$name" -Depth ($Depth + 1)
            $inner.Dispose()
        }
    } finally {
        $zip.Dispose()
    }
}

function Seed-File {
    param([string]$Path)
    if (-not (Test-Path $Path)) { return }
    $fs = [System.IO.File]::OpenRead($Path)
    try { Seed-Stream -Stream $fs -Label $Path -Depth 0 } finally { $fs.Dispose() }
}

$sources = @()
$sources += Get-ChildItem (Join-Path $GameDir 'mods') -Filter *.jar -ErrorAction SilentlyContinue
$sources += Get-Item (Join-Path $LibRoot 'net/neoforged/neoforge/21.11.45/neoforge-21.11.45-universal.jar') -ErrorAction SilentlyContinue
$sources += Get-ChildItem (Join-Path $LibRoot 'net/neoforged/fancymodloader') -Recurse -Filter *.jar -ErrorAction SilentlyContinue
$sources += Get-Item (Join-Path $LibRoot 'net/neoforged/minecraft-client-patched/21.11.45/minecraft-client-patched-21.11.45.jar') -ErrorAction SilentlyContinue

foreach ($f in $sources) { Seed-File $f.FullName }
Write-Host ("jij cache: seeded {0}, already present {1}, dir {2}" -f $script:seeded, $script:existing, $cache)
