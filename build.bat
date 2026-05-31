@echo off
REM ============================================================
REM  Build script for the Train Ticket Reservation System
REM  Requires only a JDK (no Maven, no external libraries).
REM ============================================================

setlocal
where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] JDK not found on PATH. Please install JDK 11+ and re-run.
    exit /b 1
)

if exist out rmdir /s /q out
mkdir out

REM Collect all sources into a forward-slash list (avoids Windows backslash issues with @argfile)
(for /r src\main\java %%f in (*.java) do @echo "%%f") | (powershell -NoProfile -Command "$input | ForEach-Object { $_ -replace '\\','/' }") > sources.txt

echo [1/2] Compiling...
javac -d out @sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)

echo [2/2] Packaging JAR...
jar cfm reservation.jar manifest.mf -C out .
if errorlevel 1 (
    echo [ERROR] Jar packaging failed.
    exit /b 1
)

echo.
echo BUILD SUCCESSFUL.
echo   - Classes: out\
echo   - JAR    : reservation.jar
echo.
echo Run with:  java -jar reservation.jar
endlocal
