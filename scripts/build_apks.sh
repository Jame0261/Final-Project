#!/bin/bash

# Build Script for Mobile Final Project APKs
# This script generates signed APKs for both applications

echo "=== Mobile Final Project APK Build Script ==="
echo ""

# Check if keystore exists
KEYSTORE_FILE="mobile-final.keystore"
if [ ! -f "$KEYSTORE_FILE" ]; then
    echo "Keystore not found. Creating new keystore..."
    keytool -genkey -v -keystore $KEYSTORE_FILE -alias mobile-final -keyalg RSA -keysize 2048 -validity 10000
    echo ""
fi

# Check if gradlew exists
if [ ! -f "gradlew" ]; then
    echo "Error: gradlew not found. Please run this script from the project root."
    exit 1
fi

echo "Building Sensor Recording App..."
echo "================================"
./gradlew :sensorrecording:assembleRelease

if [ $? -eq 0 ]; then
    echo "Sensor Recording APK built successfully!"
    echo "Location: sensorrecording/build/outputs/apk/release/sensorrecording-release.apk"
else
    echo "Error building Sensor Recording APK"
fi

echo ""
echo "Building Photo Gathering App..."
echo "==============================="
./gradlew :photogathering:assembleRelease

if [ $? -eq 0 ]; then
    echo "Photo Gathering APK built successfully!"
    echo "Location: photogathering/build/outputs/apk/release/photogathering-release.apk"
else
    echo "Error building Photo Gathering APK"
fi

echo ""
echo "=== Build Complete ==="
echo ""
echo "APK Locations:"
echo "- Sensor Recording: sensorrecording/build/outputs/apk/release/"
echo "- Photo Gathering: photogathering/build/outputs/apk/release/"
echo ""
echo "To install on device:"
echo "adb install sensorrecording/build/outputs/apk/release/sensorrecording-release.apk"
echo "adb install photogathering/build/outputs/apk/release/photogathering-release.apk"
