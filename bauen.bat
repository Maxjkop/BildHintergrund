@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (echo. & echo FEHLER - mach einen Screenshot davon.) else (echo. & echo FERTIG - die Mod liegt in build\libs & explorer build\libs)
pause
