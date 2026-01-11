@echo off
REM ╔════════════════════════════════════════════════════════════════╗
REM ║           Parking Application - Lancement Rapide              ║
REM ╚════════════════════════════════════════════════════════════════╝

cd /d "%~dp0"
powershell -ExecutionPolicy Bypass -File "%~dp0run.ps1" %*
