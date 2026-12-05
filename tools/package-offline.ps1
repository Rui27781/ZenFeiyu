param([string]$Out = '.build/ZenFeiyu.jar')
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$outPath = Join-Path $root $Out
New-Item -ItemType Directory -Force (Split-Path $outPath -Parent) | Out-Null
if (Test-Path $outPath) { Remove-Item $outPath -Force }

$zip = [IO.Compression.ZipFile]::Open($outPath, 'Create')
function Add-Tree([string]$dir, [string]$prefix) {
    if (-not (Test-Path $dir)) { return }
    Get-ChildItem $dir -Recurse -File | ForEach-Object {
        $rel = $_.FullName.Substring($dir.Length).TrimStart('\', '/') -replace '\\', '/'
        $name = if ($prefix) { "$prefix/$rel" } else { $rel }
        $entry = $zip.CreateEntry($name, [IO.Compression.CompressionLevel]::Optimal)
        $stream = $entry.Open()
        $bytes = [IO.File]::ReadAllBytes($_.FullName)
        $stream.Write($bytes, 0, $bytes.Length)
        $stream.Dispose()
    }
}
Add-Tree (Join-Path $root '.build/classes') ''
Add-Tree (Join-Path $root 'src/main/resources') ''
$zip.Dispose()
Write-Host ("jar ok: {0:n0} bytes" -f (Get-Item $outPath).Length)
