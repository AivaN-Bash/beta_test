@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] javac not found. Install JDK 21+ and add it to PATH.
    exit /b 1
)

echo [1/3] Cleaning previous build...
if exist out rmdir /s /q out
if exist dist rmdir /s /q dist
mkdir out
mkdir dist

echo [2/3] Compiling Java sources...
powershell -NoProfile -Command "$files = (Get-ChildItem -Path 'src\main\java' -Recurse -Filter '*.java').FullName; javac -encoding UTF-8 -d out $files"
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)

echo [3/3] Packaging standalone dist\TheLedgerOfVeyr.jar (with embedded resources)...
jar cfe dist\TheLedgerOfVeyr.jar main.Main -C out . resources
if errorlevel 1 (
    echo [ERROR] JAR packaging failed.
    exit /b 1
)

echo [OK] Build complete. Run with: java -jar dist\TheLedgerOfVeyr.jar
endlocal
