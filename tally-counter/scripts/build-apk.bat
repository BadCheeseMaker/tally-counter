@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle 8.9+ est requis. Installe Gradle puis relance ce script.
  exit /b 1
)
gradle --no-daemon assembleDebug
if errorlevel 1 exit /b %errorlevel%
echo.
echo APK cree : app\build\outputs\apk\debug\app-debug.apk
