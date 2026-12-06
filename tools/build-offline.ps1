param(
    [switch]$SkipDelombok,
    [int]$MaxErrors = 200
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$jdk = 'C:\Users\Administrator\.gradle\jdks\eclipse_adoptium-21-amd64-windows\jdk-21.0.13.1+2'
$libroot = 'D:\netease_minecraft_neoforge\libraries'
$work = Join-Path $root '.build'
$delombokDir = Join-Path $work 'delombok'
$classesDir = Join-Path $work 'classes'
$lombok = (Get-ChildItem 'C:\Users\Administrator\.gradle\caches\modules-2\files-2.1\org.projectlombok\lombok' -Recurse -Filter 'lombok-*.jar' | Select-Object -First 1).FullName

if (-not $SkipDelombok) {
    if (Test-Path $delombokDir) { Remove-Item $delombokDir -Recurse -Force }
    New-Item -ItemType Directory -Force $delombokDir | Out-Null
    & cmd.exe /c "`"$jdk\bin\java.exe`" -jar `"$lombok`" delombok `"$root\src\main\java`" -d `"$delombokDir`" --encoding UTF-8 > `"$work\delombok.log`" 2>&1"
    if ($LASTEXITCODE -ne 0) { Get-Content "$work\delombok.log" -Tail 20; throw 'delombok failed' }
    Write-Host 'delombok ok'
}

$cp = New-Object System.Collections.Generic.List[string]
$json = Get-Content 'D:\netease_minecraft_neoforge\versions\1.21.11\1.21.11.json' -Raw | ConvertFrom-Json
foreach ($lib in $json.libraries) {
    $path = $lib.downloads.artifact.path
    if (-not $path) { continue }
    $full = Join-Path $libroot ($path -replace '/', '\')
    if (Test-Path $full) { $cp.Add(($full -replace '\\', '/')) }
}
$patched = Join-Path $libroot 'net/neoforged/minecraft-client-patched/21.11.45/minecraft-client-patched-21.11.45.jar'
$cp.Add(($patched -replace '\\', '/'))
$neoforge = Join-Path $libroot 'net/neoforged/neoforge/21.11.45/neoforge-21.11.45-universal.jar'
$cp.Add(($neoforge -replace '\\', '/'))
$cp.Add(($lombok -replace '\\', '/'))
$jsr = 'C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.findbugs/jsr305/3.0.2/25ea2e8b0c338a877313bd4672d3fe056ea78f0d/jsr305-3.0.2.jar'
$cp.Add($jsr)
$ann = 'C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/org.jetbrains/annotations/24.0.1/13c5c75c4206580aa4d683bffee658caae6c9f43/annotations-24.0.1.jar'
$cp.Add($ann)
$jlayer = Join-Path $root 'libs/jlayer-1.0.1.jar'
if (Test-Path $jlayer) { $cp.Add(($jlayer -replace '\\', '/')) }

$argFile = Join-Path $work 'javac.args'
$lines = @('-encoding', 'UTF-8', '-proc:none', '-nowarn', '-Xmaxerrs', "$MaxErrors", '-d', "`"$($classesDir -replace '\\','/')`"", '-cp', "`"$($cp -join ';')`"")
Get-ChildItem $delombokDir -Recurse -Filter *.java | ForEach-Object { $lines += '"' + ($_.FullName -replace '\\', '/') + '"' }
[IO.File]::WriteAllLines($argFile, $lines, [Text.UTF8Encoding]::new($false))

if (Test-Path $classesDir) { Remove-Item $classesDir -Recurse -Force }
New-Item -ItemType Directory -Force $classesDir | Out-Null
& cmd.exe /c "`"$jdk\bin\javac.exe`" -J-Duser.language=en -J-Duser.country=US @$argFile > `"$work\javac.log`" 2>&1"
$code = $LASTEXITCODE
$text = [IO.File]::ReadAllText((Join-Path $work 'javac.log'), [Text.UTF8Encoding]::new($false))
$utf8 = Join-Path $work 'javac-utf8.log'
[IO.File]::WriteAllText($utf8, $text, [Text.UTF8Encoding]::new($false))
if ($code -ne 0) {
    Write-Host "javac failed ($code). Errors:"
    Select-String -Path $utf8 -Pattern 'error:' | Select-Object -First $MaxErrors | ForEach-Object { $_.Line }
    exit 1
}
if (Test-Path $jlayer) { Push-Location $classesDir; & "$jdk\bin\jar.exe" xf "$jlayer"; Pop-Location }
Write-Host 'javac ok'
