@echo off
rem Wrapper: PowerShell execution policy may block .ps1 files
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0render-diagrams.ps1" %*
