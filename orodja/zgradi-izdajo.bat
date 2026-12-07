@echo off
chcp 65001 >nul
rem Zgradi podpisan izdajni APK (potrebuje podpis\keystore.properties - glej ustvari-podpisni-kljuc.bat).
cd /d "%~dp0.."
if not exist podpis\keystore.properties (
  echo Ni podpisnega kljuca. Najprej pozeni orodja\ustvari-podpisni-kljuc.bat
  goto konec
)
call gradlew.bat testDebugUnitTest assembleRelease || goto napaka
for /f "tokens=2 delims==" %%v in ('findstr VERSION_NAME version.properties') do set VER=%%v
if not exist izdaje mkdir izdaje
copy /y app\build\outputs\apk\release\app-release.apk "izdaje\WhiteSmokeOBD-%VER%.apk" >nul
echo.
echo Gotovo: izdaje\WhiteSmokeOBD-%VER%.apk
goto konec
:napaka
echo Gradnja ni uspela - preberi sporocilo zgoraj.
:konec
pause
