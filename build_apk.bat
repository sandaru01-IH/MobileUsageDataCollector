@echo off
echo Building Research Data Collector APK...
echo.

REM Check if gradlew exists
if not exist "gradlew.bat" (
    echo Error: gradlew.bat not found. Make sure you're in the project root directory.
    pause
    exit /b 1
)

echo Cleaning previous builds...
call gradlew clean

echo Building debug APK...
call gradlew assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Build successful!
    echo APK location: app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo To install on your device:
    echo 1. Enable Developer Options on your Android device
    echo 2. Enable USB Debugging
    echo 3. Connect device via USB
    echo 4. Run: adb install app\build\outputs\apk\debug\app-debug.apk
    echo.
) else (
    echo.
    echo Build failed! Check the error messages above.
    echo.
)

pause


