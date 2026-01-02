@echo off
REM Start the AHK macro in the background
start "" "%~dp0macro.ahk"

REM Run the Java command
java -cp "libs/jnativehook-2.0.3.jar;src" MacroToggler

pause
