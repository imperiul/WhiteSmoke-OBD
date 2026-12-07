@echo off
chcp 65001 >nul
rem Namesti zadnji zgrajeni APK na telefon, povezan s kablom USB (na telefonu vklopljeno "Razhroscevanje USB").
cd /d "%~dp0.."
set ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe
set APK=app\build\outputs\apk\debug\app-debug.apk
if exist app\build\outputs\apk\release\app-release.apk set APK=app\build\outputs\apk\release\app-release.apk
"%ADB%" devices
"%ADB%" install -r "%APK%" && echo Namesceno: %APK%
pause
