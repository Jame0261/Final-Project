@echo off
REM Build Script for Mobile Final Project APKs (Windows)
REM This script generates signed APKs for both applications

echo === Mobile Final Project APK Build Script ===
echo.

REM Check if keystore exists
if not exist "mobile-final.keystore" (
    echo Keystore not found. Creating new keystore...
    keytool -genkey -v -keystore mobile-final.keystore -alias mobile-final -keyalg RSA -keysize 2048 -validity 10000
    echo.
)

REM Check if gradlew exists
if not exist "gradlew.bat" (
    echo Error: gradlew.bat not found. Please run this script from the project root.
    pause
    exit /b 1
)

echo Building Sensor Recording App...
echo ================================
call gradlew.bat :sensorrecording:assembleRelease

if %ERRORLEVEL% EQU 0 (
    echo Sensor Recording APK built successfully!
    echo Location: sensorrecording\build\outputs\apk\release\sensorrecording-release.apk
) else (
    echo Error building Sensor Recording APK
)

echo.
echo Building Photo Gathering App...
echo ================================
call gradlew.bat :photogathering:assembleRelease

if %ERRORLEVEL% EQU 0 (
    echo Photo Gathering APK built successfully!
    echo Location: photogathering\build\outputs\apk\release\photogathering-release.apk
) else (
    echo Error building Photo Gathering APK
)

echo.
echo === Build Complete ===
echo.
echo APK Locations:
echo - Sensor Recording: sensorrecording\build\outputs\apk\release\
echo - Photo Gathering: photogathering\build\outputs\apk\release\
echo.
echo To install on device:
echo adb install sensorrecording\build\outputs\apk\release\sensorrecording-release.apk
echo adb install photogathering\build\outputs\apk\release\photogathering-release.apk
echo.
pause
