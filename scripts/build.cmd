@echo off
rem Wrapper: PowerShell execution policy may block .ps1 files
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" %*
