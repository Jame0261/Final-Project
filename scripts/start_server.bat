@echo off
REM Start Web Server for Mobile Final Project (Windows)

echo Starting Mobile Final Web Server...
echo.

REM Check if Node.js is installed
node --version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo Error: Node.js is not installed or not in PATH
    echo Please install Node.js from https://nodejs.org/
    pause
    exit /b 1
)

REM Navigate to webserver directory
cd webserver

REM Check if node_modules exists
if not exist "node_modules" (
    echo Installing dependencies...
    call npm install
    if %ERRORLEVEL% NEQ 0 (
        echo Error installing dependencies
        pause
        exit /b 1
    )
)

echo Starting server on http://localhost:8080
echo Press Ctrl+C to stop the server
echo.

REM Start the server
call npm start
