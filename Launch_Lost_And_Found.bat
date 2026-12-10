@echo off
title Lost and Found Management System
color 0B

echo ===================================================================
echo             Lost and Found System Launcher for Windows            
echo ===================================================================
echo.

:: Try to compile first
echo Checking Java Compiler (javac)...
where javac >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo Compiling source files...
    javac *.java
    if %ERRORLEVEL% NEQ 0 (
        color 0C
        echo [WARNING] Compilation failed! Will try to run pre-compiled files if available.
        echo.
    )
) else (
    echo [INFO] Java Compiler (javac) not found. Skipping compilation.
)

:: Verify if Main.class exists
if not exist Main.class (
    color 0C
    echo [ERROR] Main.class not found!
    echo Please ensure Java JDK is installed and JDK's bin folder is in your PATH.
    echo.
    pause
    exit /b 1
)

echo Starting Lost and Found Management System...
echo.
java Main
echo.
echo ===================================================================
echo Application has closed.
echo ===================================================================
pause
