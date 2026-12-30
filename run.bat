@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] JDK 21+ is required to compile and run The Ledger of Veyr.
    pause
    exit /b 1
)

if not exist out mkdir out
powershell -NoProfile -Command "$files = (Get-ChildItem -Path 'src\main\java' -Recurse -Filter '*.java').FullName; javac -encoding UTF-8 -d out $files"
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

java -Dsun.java2d.uiScale=1.0 -cp out main.Main
endlocal
