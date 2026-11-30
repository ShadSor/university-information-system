# Сборка без Maven: javac + jar (Windows PowerShell 5.1+)
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$classes = Join-Path $root 'out\classes'
$jar = Join-Path $root 'out\university-information-system.jar'

if (Test-Path $classes) { Remove-Item $classes -Recurse -Force }
New-Item -ItemType Directory -Force -Path $classes | Out-Null

$sources = Get-ChildItem -Path (Join-Path $root 'src\main\java') -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

Write-Host "Компиляция $($sources.Count) файлов..."
& javac -encoding UTF-8 -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw "javac завершился с кодом $LASTEXITCODE" }

Write-Host "Упаковка JAR..."
$jarArgs = @('--create', '--file', $jar, '--main-class', 'ru.vsu.uis.app.Main', '-C', $classes, '.')
& jar @jarArgs
if ($LASTEXITCODE -ne 0) { throw "jar завершился с кодом $LASTEXITCODE" }

Write-Host "Готово: $jar"
