@echo off
REM ============================================================
REM  Runner for the Train Ticket Reservation System.
REM  Auto-builds if class files are missing.
REM ============================================================

if not exist out\com\reservation\ReservationApp.class (
    echo [INFO] Classes not found - building first...
    call build.bat
    if errorlevel 1 exit /b 1
)

java -cp out com.reservation.ReservationApp
