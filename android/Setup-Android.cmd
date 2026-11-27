@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0Setup-Android.ps1"
if errorlevel 1 echo Setup or build failed. See the error above.
pause
