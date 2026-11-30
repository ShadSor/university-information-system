# Перегенерация UML-диаграмм из PlantUML-исходников
param(
    [string]$PlantUmlJar = "plantuml.jar"
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$diagrams = Join-Path $root 'docs\diagrams'

if (-not (Test-Path $PlantUmlJar)) {
    throw "Не найден plantuml.jar: $PlantUmlJar. Скачайте его с https://plantuml.com/download и передайте путь параметром -PlantUmlJar."
}

$files = Get-ChildItem -Path $diagrams -Filter *.puml | ForEach-Object { $_.FullName }
if ($files.Count -eq 0) {
    throw "В $diagrams нет .puml файлов"
}

$env:PLANTUML_LIMIT_SIZE = '12000'
& java -jar $PlantUmlJar -tpng -charset UTF-8 @files
if ($LASTEXITCODE -ne 0) { throw "PlantUML (PNG) завершился с кодом $LASTEXITCODE" }

& java -jar $PlantUmlJar -tsvg -charset UTF-8 @files
if ($LASTEXITCODE -ne 0) { throw "PlantUML (SVG) завершился с кодом $LASTEXITCODE" }

Write-Host "Готово: $($files.Count) диаграмм в $diagrams"
