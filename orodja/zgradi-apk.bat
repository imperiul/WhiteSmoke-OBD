@echo off
chcp 65001 >nul
rem Zgradi APK za objavo (podpis debug, brez razhroscevanja) in pozene preizkuse. Rezultat: izdaje\WhiteSmokeOBD-<razlicica>-debug.apk
cd /d "%~dp0.."
call gradlew.bat testDebugUnitTest assembleObjava || goto napaka
for /f "tokens=2 delims==" %%v in ('findstr VERSION_NAME version.properties') do set VER=%%v
if not exist izdaje mkdir izdaje
copy /y app\build\outputs\apk\objava\app-objava.apk "izdaje\WhiteSmokeOBD-%VER%-debug.apk" >nul
echo.
echo Gotovo: izdaje\WhiteSmokeOBD-%VER%-debug.apk
goto konec
:napaka
echo Gradnja ni uspela - preberi sporocilo zgoraj.
:konec
pause
