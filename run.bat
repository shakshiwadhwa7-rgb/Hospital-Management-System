@echo off
echo ==========================================
echo    Hospital Management System - Setup
echo ==========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH.
    echo Download from: https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b
)

echo [1/2] Setting up database...
mysql -u root < database\schema.sql >nul 2>&1
if %errorlevel% neq 0 (
    echo NOTE: Could not auto-setup database.
    echo Please run database\schema.sql manually in MySQL Workbench.
    echo After that, press any key to continue...
    pause >nul
)
echo       Database ready.
echo.

echo [2/2] Starting Hospital Management System...
echo ==========================================
echo.
java -jar target\Hospital-Management-System-1.0.jar
pause
