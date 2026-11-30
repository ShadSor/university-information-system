# Запуск приложения: demo (по умолчанию) или интерактивное меню
param([switch]$Interactive)

$root = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $root 'out\university-information-system.jar'

if (-not (Test-Path $jar)) {
    & (Join-Path $PSScriptRoot 'build.ps1')
}

$consoleEncoding = [Console]::OutputEncoding
try {
    [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
    if ($Interactive) {
        & java "-Dfile.encoding=UTF-8" -jar $jar --interactive
    } else {
        & java "-Dfile.encoding=UTF-8" -jar $jar
    }
} finally {
    [Console]::OutputEncoding = $consoleEncoding
}
